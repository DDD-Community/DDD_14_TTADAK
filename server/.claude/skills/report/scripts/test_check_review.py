#!/usr/bin/env python3
"""check_review.py의 커밋 계획 검사에서 기준 브랜치를 고르는 동작을 임시 git 저장소로 확인한다.

사용(server/에서): python3 -m unittest discover -s .claude/skills/report/scripts -p 'test_*.py'
"""
import contextlib
import io
import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_review


def git(repo, *args):
    subprocess.run(["git", "-C", str(repo), *args], check=True, capture_output=True)


def commit_file(repo, name, text="x\n"):
    path = repo / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text)
    git(repo, "add", name)
    git(repo, "-c", "user.name=t", "-c", "user.email=t@t", "commit", "-m", name)


def review_data(commits):
    return {"title": "t", "verdict": "v", "summary": "s", "decisions": [], "reviewerCounts": {"block": 0, "advice": 0},
            "findings": [], "notSeen": [], "spec": None, "acceptance": [], "decidedByAI": [], "checks": [],
            "commits": commits, "onApprove": []}


class BaseBranchTest(unittest.TestCase):
    """origin/main 위에 앞 PR(front)이 있고, 그 위에 이 티켓(stack)을 쌓은 상황이다."""

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        repo = Path(self.tmp.name)
        self.root = repo / "server"
        git(repo, "init", "-q", "-b", "main")
        commit_file(repo, "server/base.txt")
        git(repo, "update-ref", "refs/remotes/origin/main", "HEAD")
        git(repo, "checkout", "-q", "-b", "front")
        commit_file(repo, "server/front.txt")
        git(repo, "checkout", "-q", "-b", "stack")
        commit_file(repo, "server/stack.txt")
        self.commits = [{"files": ["stack.txt"]}]

    def test_기준_브랜치를_지정하면_갈라진_지점부터의_변경만_비교한다(self):
        files, problem = check_review.changed_files(self.root, "front")
        self.assertIsNone(problem)
        self.assertEqual(set(files), {"stack.txt"})
        self.assertEqual(check_review.check(review_data(self.commits), self.root, "front"), [])

    def test_기준_브랜치를_지정하지_않으면_origin_main을_쓴다(self):
        files, problem = check_review.changed_files(self.root)
        self.assertIsNone(problem)
        self.assertEqual(set(files), {"front.txt", "stack.txt"})
        problems = check_review.check(review_data(self.commits), self.root)
        self.assertEqual(problems, ["어느 커밋에도 속하지 않는 파일: front.txt"])

    def test_기준_브랜치를_읽지_못하면_그_이름을_알린다(self):
        problems = check_review.check(review_data(self.commits), self.root, "no-such-branch")
        self.assertEqual(len(problems), 1)
        self.assertIn("no-such-branch", problems[0])

    def test_인자의_기준_브랜치를_읽는다(self):
        self.assertEqual(check_review.parse_args(["--base", "front", "a.js"]), ("a.js", "front"))
        self.assertEqual(check_review.parse_args(["a.js"]), ("a.js", "origin/main"))
        self.assertEqual(check_review.parse_args([]), (".review/review-data.js", "origin/main"))
        self.assertEqual(check_review.parse_args(["--base", "front"]), (".review/review-data.js", "front"))

    def test_main이_기준_브랜치를_통계까지_넘긴다(self):
        data = self.root / ".review" / "review-data.js"
        data.parent.mkdir()
        data.write_text("window.REVIEW = " + json.dumps(review_data(self.commits)) + ";\n")
        before = Path.cwd()
        os.chdir(self.root)
        self.addCleanup(os.chdir, before)

        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(check_review.main(["--base", "front", ".review/review-data.js"]), 0)
        stats = (data.parent / "review-stats.js").read_text()
        self.assertEqual(json.loads(stats.removeprefix("window.REVIEW_STATS = ").strip().rstrip(";"))["total"]["files"], 1)

        with contextlib.redirect_stderr(io.StringIO()):
            self.assertEqual(check_review.main([".review/review-data.js"]), 1)

    def test_기준_브랜치가_없거나_옵션처럼_보이면_거절한다(self):
        for argv in (["--base"], ["--base", "--output=x"]):
            with self.assertRaises(SystemExit):
                check_review.parse_args(argv)


if __name__ == "__main__":
    unittest.main()
