import iconCopy from '@/shared/assets/icon-copy.svg';
import iconFileText from '@/shared/assets/icon-file-text.svg';
import iconFolder from '@/shared/assets/icon-folder.svg';
import { Icon } from '@/shared/ui/Icon';

/** 파일 아이콘 세 개를 부채꼴로 놓은 묶음. 위치·기울기는 Figma "파일 아이콘"(166×84) 값. 색은 글자 색을 따른다. */
export const FileIconCluster = () => (
  <div aria-hidden className="relative h-21 w-41.5 shrink-0">
    <Icon src={iconFileText} className="absolute top-[52px] left-[11.5px] size-8 -rotate-15" />
    <Icon src={iconCopy} className="absolute top-7 left-[65px] size-9" />
    <Icon src={iconFolder} className="absolute top-[52px] left-[122.5px] size-8 rotate-15" />
  </div>
);
