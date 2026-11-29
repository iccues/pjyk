const integerFormatter = new Intl.NumberFormat("en-US", { maximumFractionDigits: 0 });

/**
 * 格式化为带千分位的整数
 */
export const formatInteger = (value: number): string => integerFormatter.format(value);
