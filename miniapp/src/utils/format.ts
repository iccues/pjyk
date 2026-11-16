/**
 * 千分位整数，例如 12345.6 → "12,346"
 */
export const formatInteger = (value: number): string =>
  Math.round(value)
    .toString()
    .replace(/\B(?=(\d{3})+(?!\d))/g, ",");
