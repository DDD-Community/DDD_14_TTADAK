#!/usr/bin/env python3
"""check_review.py의 기준 브랜치 고르기와 근거 위치 검사를 임시 git 저장소로 확인한다.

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


class LocationEvidenceTest(unittest.TestCase):
    """server/와 .github/가 있는 저장소 옆에 저장소 밖의 파일이 있는 상황이다."""

    WORKFLOW = "../.github/workflows/server-cd.yml"

    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.repo = Path(self.tmp.name) / "repo"
        self.root = self.repo / "server"
        self.repo.mkdir()
        git(self.repo, "init", "-q", "-b", "main")
        commit_file(self.repo, "server/base.txt")
        commit_file(self.repo, ".github/workflows/server-cd.yml", "a\nb\nc\nd\n")
        (Path(self.tmp.name) / "outside.txt").write_text("x\n")

    def location(self, location, by_reviewer=False):
        return check_review.check_location("AC-1", location, self.root, by_reviewer)

    def test_server_밖의_저장소_파일을_근거로_받는다(self):
        self.assertEqual(self.location(f"{self.WORKFLOW}:2-4"), [])

    def test_저장소_밖의_파일은_거절한다(self):
        problems = self.location("../../outside.txt:1")
        self.assertEqual(len(problems), 1)
        self.assertIn("근거의 파일이 없음", problems[0])

    def test_server_밖의_파일도_없는_줄은_거절한다(self):
        problems = self.location(f"{self.WORKFLOW}:3-5")
        self.assertEqual(len(problems), 1)
        self.assertIn("근거의 줄이 파일 밖", problems[0])

    def test_리뷰_뒤에_줄이_준_server_밖의_파일은_리뷰한_커밋에서_본다(self):
        head = subprocess.run(["git", "-C", str(self.repo), "rev-parse", "HEAD"], check=True, capture_output=True, text=True)
        (self.root / ".review").mkdir()
        (self.root / ".review" / "reviewed-head").write_text(head.stdout)
        commit_file(self.repo, ".github/workflows/server-cd.yml", "a\n")
        self.assertEqual(self.location(f"{self.WORKFLOW}:2-4", by_reviewer=True), [])
        self.assertEqual(len(self.location(f"{self.WORKFLOW}:2-4")), 1)

    def test_server_밖의_근거가_있는_리뷰_데이터로_화면을_만든다(self):
        git(self.repo, "update-ref", "refs/remotes/origin/main", "HEAD")
        review = self.root / ".review"
        review.mkdir()
        (self.root / "spec.md").write_text("# 배포\n\n## 수용 기준\n| 번호 | 상황 | 결과 |\n|---|---|---|\n| AC-1 | 병합 | 빌드 |\n")
        (review / "diff.patch").write_text("diff --git a/docs/spec.md b/docs/spec.md\n")
        (review / "review.md").write_text(
            f"## 수용 기준\n| 번호 | 확인하는 테스트 | 판정 |\n|---|---|---|\n| AC-1 | `{self.WORKFLOW}:2-4` | 확인함 |\n")
        data = review_data([])
        data["spec"] = "spec.md"
        data["acceptance"] = [{"id": "AC-1", "verdict": "확인함", "tests": [f"{self.WORKFLOW}:2-4"]}]
        (review / "review-data.js").write_text("window.REVIEW = " + json.dumps(data) + ";\n")
        before = Path.cwd()
        os.chdir(self.root)
        self.addCleanup(os.chdir, before)

        out, err = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            code = check_review.main([".review/review-data.js"])
        self.assertEqual(code, 0, err.getvalue())
        self.assertTrue((review / "code-review.html").is_file())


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
