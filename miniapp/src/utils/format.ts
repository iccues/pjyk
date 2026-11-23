/**
 * 千分位整数，例如 12345.6 → "12,346"
 */
export const formatInteger = (value: number): string =>
  Math.round(value)
    .toString()
    .replace(/\B(?=(\d{3})+(?!\d))/g, ",");

/**
 * 以万为单位拆成数值和单位，例如 1215028 → { value: "121.5", unit: "万" }
 */
export const formatWan = (value: number): { value: string; unit: string } =>
  value < 10000
    ? { value: formatInteger(value), unit: "" }
    : { value: String(Math.round(value / 1000) / 10), unit: "万" };
