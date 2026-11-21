import type { ListLayout } from "@/constants/filters";
import type { Season, SortBy } from "@/graphql/generated/graphql";

import { formatSeason, SEASONS } from "./season";

export interface ListFilters {
  year?: number;
  season?: Season;
  sortBy: SortBy;
}

const SORT_BYS = ["SCORE", "POPULARITY"] as const satisfies readonly SortBy[];

const LIST_PAGE = "/pages/list/index";

/**
 * 从页面参数解析筛选条件，无效值忽略
 */
export const parseListFilters = (options: Record<string, string | undefined>): ListFilters => {
  const year = /^\d{4}$/.test(options.year ?? "") ? Number(options.year) : undefined;
  const season = SEASONS.find((item) => item === options.season);
  const sortBy = SORT_BYS.find((item) => item === options.sortBy) ?? "SCORE";
  // 没有年份时忽略季度
  return { year, season: year != null ? season : undefined, sortBy };
};

/**
 * 从页面参数解析布局，默认为网格
 */
export const parseListLayout = (options: Record<string, string | undefined>): ListLayout =>
  options.layout === "list" ? "list" : "grid";

/**
 * 列表页地址，默认值不写进参数
 */
export const listPageUrl = (filters: Partial<ListFilters>, layout?: ListLayout): string => {
  const params: string[] = [];
  if (filters.year != null) {
    params.push(`year=${filters.year}`);
    if (filters.season) params.push(`season=${filters.season}`);
  }
  if (filters.sortBy && filters.sortBy !== "SCORE") params.push(`sortBy=${filters.sortBy}`);
  if (layout === "list") params.push("layout=list");
  return params.length > 0 ? `${LIST_PAGE}?${params.join("&")}` : LIST_PAGE;
};

/**
 * 列表标题，例如 2024年10月动画、2024年动画、全部动画
 */
export const describeListFilters = (filters: ListFilters): string => {
  if (filters.year == null) return "全部动画";
  if (filters.season) return `${formatSeason(filters.year, filters.season)}动画`;
  return `${filters.year}年动画`;
};
