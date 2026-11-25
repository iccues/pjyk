import type { Season } from "@/graphql/generated/graphql";

export const SEASONS = ["WINTER", "SPRING", "SUMMER", "FALL"] as const satisfies readonly Season[];

export const SEASON_NAME_MAP: Record<Season, string> = {
  WINTER: "1月",
  SPRING: "4月",
  SUMMER: "7月",
  FALL: "10月",
};

/**
 * 月份（1–12）所在的季度
 */
export const seasonOfMonth = (month: number): Season => SEASONS[Math.floor((month - 1) / 3)];

/**
 * 开播年月所属的季度，每季提前一个月开始，例如 9 月属于 10 月季度，12 月属于次年 1 月季度
 */
export const seasonOfStartMonth = (
  year: number,
  month: number,
): { year: number; season: Season } =>
  month === 12 ? { year: year + 1, season: "WINTER" } : { year, season: seasonOfMonth(month + 1) };

/**
 * 季度名称，例如 2024年10月
 */
export const formatSeason = (year: number, season: Season): string =>
  `${year}年${SEASON_NAME_MAP[season]}`;
