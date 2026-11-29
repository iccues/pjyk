import type { Season } from "@/graphql/generated/graphql";

/**
 * 根据月份（1-12）返回所在季度
 */
export const getSeasonByMonth = (month: number): Season => {
  if (month <= 3) return "WINTER";
  if (month <= 6) return "SPRING";
  if (month <= 9) return "SUMMER";
  return "FALL";
};

/**
 * 开播年月所属的季度，每季提前一个月开始，例如 9 月属于 10 月季度，12 月属于次年 1 月季度
 */
export const getSeasonByStartMonth = (
  year: number,
  month: number,
): { year: number; season: Season } =>
  month === 12
    ? { year: year + 1, season: "WINTER" }
    : { year, season: getSeasonByMonth(month + 1) };
