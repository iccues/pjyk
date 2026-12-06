package com.yukiani.server.config;

import lombok.Data;

/**
 * 单个外部平台参与评分和热度计算的归一化参数。
 */
@Data
public class PlatformConfig {
    /** 归一化热度在综合热度中的权重；默认 0，不参与计算。 */
    private double popularityWeight = 0;

    /** 热度归一化基准，原始热度等于该值时归一化为 10000；未配置或非正数时不计算归一化热度。 */
    private Double popularityMedian;

    /** 归一化评分在综合评分中的权重；默认 0，不参与计算。 */
    private double scoreWeight = 0;

    /** 评分平滑的先验强度；未配置时不平滑。 */
    private Double scorePriorStrength;

    /** 评分均值，用于评分平滑和 z-score 标准化；未配置时不计算归一化评分。 */
    private Double scoreMean;

    /** 评分标准差，用于 z-score 标准化；未配置或非正数时不计算归一化评分。 */
    private Double scoreStd;
}
