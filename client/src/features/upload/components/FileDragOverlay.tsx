import iconCopy from '@/shared/assets/icon-copy.svg';
import iconFileText from '@/shared/assets/icon-file-text.svg';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { Icon } from '@/shared/ui';

// 0.2초 ease-out으로 나타난다(Figma 프로토타입 Smart Animate).
const FADE_IN = 'transition-opacity duration-200 ease-out starting:opacity-0';

/**
 * 파일을 끌고 오는 동안 헤더 아래를 덮는 안내. Figma "2.1.1 영역 위에 놓기"(1234:21834).
 * 1920×1080에서 1880×980 상자라 좌우·아래 20, 위는 헤더 높이 80이다.
 * 놓기는 창에서 받으므로(useWindowFileDrop) 덮개는 이벤트를 가로채지 않는다.
 */
export const FileDragOverlay = () => (
  <div aria-hidden className="pointer-events-none">
    <div
      className={`fixed inset-x-5 top-20 bottom-5 z-40 rounded-40 border-3 border-brand bg-backdrop/78 backdrop-blur-[7.5px] ${FADE_IN}`}
    />
    {/* Figma에서 안내 묶음은 덮개가 아니라 창의 가운데에 있다.
        backdrop-filter가 fixed 자식의 기준을 바꾸므로 덮개 안에 넣지 않고 형제로 둔다. */}
    <div
      className={`fixed inset-0 z-40 flex flex-col items-center justify-center gap-5.5 text-white ${FADE_IN}`}
    >
      {/* 아이콘 위치·기울기는 Figma "파일 아이콘"(166×84) 값 */}
      <div className="relative h-21 w-41.5">
        <Icon src={iconFileText} className="absolute top-[52px] left-[11.5px] size-8 -rotate-15" />
        <Icon src={iconCopy} className="absolute top-7 left-[65px] size-9" />
        <Icon src={iconFolder} className="absolute top-[52px] left-[122.5px] size-8 rotate-15" />
      </div>
      <div className="flex flex-col items-center gap-1">
        <p className="text-body-24 font-bold">파일을 여기에 놓으세요</p>
        <p className="text-caption-16 font-semibold">PDF · DOCX · TXT · MD 파일, 20MB까지</p>
      </div>
    </div>
  </div>
);
