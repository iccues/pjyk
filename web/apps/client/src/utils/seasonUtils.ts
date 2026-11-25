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
