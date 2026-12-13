import { useEffect, useState } from 'react';

const measure = () => {
  const root = document.documentElement;
  // 스크롤이 생기지 않을 만큼 짧으면 맨 위에서도 보여 준다. 숨기면 회차 나누기를 누를 곳이 없다.
  return window.scrollY > 0 || root.scrollHeight <= window.innerHeight;
};

/**
 * 하단 바를 보여 줄지. Figma 2 자료 넣기 메모(1234:22565): 스크롤이 조금이라도 내려가면 보여 주고,
 * 맨 위로 돌아오면 숨긴다. 내용이 바뀌어 페이지 높이가 달라질 때도 다시 잰다.
 */
export const useScrolledOrFits = () => {
  const [visible, setVisible] = useState(measure);

  useEffect(() => {
    const update = () => setVisible(measure());
    update();
    window.addEventListener('scroll', update, { passive: true });
    window.addEventListener('resize', update);
    // 테스트 환경(jsdom)에는 ResizeObserver가 없다.
    const observer = typeof ResizeObserver === 'undefined' ? undefined : new ResizeObserver(update);
    observer?.observe(document.body);
    return () => {
      window.removeEventListener('scroll', update);
      window.removeEventListener('resize', update);
      observer?.disconnect();
    };
  }, []);

  return visible;
};
