import type { Season, SortBy } from "@/graphql/generated/graphql";
import { SEASON_NAME_MAP, SEASONS } from "@/utils/season";

export type ListLayout = "grid" | "list";

export interface SelectOption<T> {
  label: string;
  value: T;
}

// 最早可选的年份
const EARLIEST_YEAR = 1990;

const currentYear = new Date().getFullYear();

/**
 * 年份选项，从今年倒序到最早年份，第一项为全部
 */
export const YEAR_OPTIONS: SelectOption<number | undefined>[] = [
  { label: "全部年份", value: undefined },
  ...Array.from({ length: currentYear - EARLIEST_YEAR + 1 }, (_, index) => ({
    label: `${currentYear - index}年`,
    value: currentYear - index,
  })),
];

/**
 * 季度选项，第一项为全部
 */
export const SEASON_OPTIONS: SelectOption<Season | undefined>[] = [
  { label: "全部季度", value: undefined },
  ...SEASONS.map((season) => ({ label: SEASON_NAME_MAP[season], value: season })),
];

/**
 * 排序名称
 */
export const SORT_BY_LABELS: Record<SortBy, string> = {
  SCORE: "评分",
  POPULARITY: "热度",
};
