/**
 * 动画各语言标题，字段可缺省
 */
export interface AnimeTitleFields {
  titleCn?: string | null;
  titleNative?: string | null;
  titleRomaji?: string | null;
  titleEn?: string | null;
}

/**
 * 优先取中文标题，没有时取原文标题
 */
export const getDisplayTitle = (title: AnimeTitleFields): string =>
  title.titleCn || title.titleNative || "";

/**
 * 主标题以外的其他标题，按原文、罗马音、英文排列并去重
 */
export const getSubTitles = (title: AnimeTitleFields): string[] => {
  const displayTitle = getDisplayTitle(title);
  const candidates = [title.titleNative, title.titleRomaji, title.titleEn];

  return [...new Set(candidates)].filter((t): t is string => !!t && t !== displayTitle);
};
