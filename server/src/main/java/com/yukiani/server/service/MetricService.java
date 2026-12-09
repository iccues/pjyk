package com.yukiani.server.service;

import com.yukiani.server.config.PlatformConfigProperties;
import com.yukiani.server.entity.Anime;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.Platform;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 根据各平台归一化指标及权重计算动画的综合评分和热度。
 */
@Service
public class MetricService {

    @Resource
    PlatformConfigProperties platformConfigProperties;

    @Transactional
    public void calculateMetric(Anime anime) {
        calculateAverageScore(anime);
        calculatePopularity(anime);
    }

    /**
     * 按平台权重计算归一化评分的加权平均值。
     */
    @Transactional
    public void calculateAverageScore(Anime anime) {
        double totalScore = 0.0;
        double totalWeight = 0;

        for (Mapping mapping : anime.getMappings()) {
            Double normalizedScore = mapping.getNormalizedScore();
            if (normalizedScore != null) {
                double weight = getScoreWeight(mapping.getPlatformKey().getPlatform());
                totalScore += normalizedScore * weight;
                totalWeight += weight;
            }
        }

        if (totalWeight > 0) {
            anime.setAverageScore(totalScore / totalWeight);
        } else  {
            anime.setAverageScore(null);
        }
    }

    private double getScoreWeight(Platform platform) {
        return platformConfigProperties.getConfig(platform).getScoreWeight();
    }


    /**
     * 按平台权重计算有效平台热度的加权几何平均值；没有有效热度时为 {@code null}。
     */
    @Transactional
    public void calculatePopularity(Anime anime) {
        double totalLogPopularity = 0.0;
        double totalWeight = 0;

        for (Mapping mapping : anime.getMappings()) {
            Double popularity = mapping.getPopularity();
            if (popularity != null && popularity > 0) {
                double weight = getPopularityWeight(mapping.getPlatformKey().getPlatform());
                totalLogPopularity += Math.log(popularity) * weight;
                totalWeight += weight;
            }
        }

        if (totalWeight > 0) {
            anime.setPopularity(Math.exp(totalLogPopularity / totalWeight));
        } else {
            anime.setPopularity(null);
        }
    }

    private double getPopularityWeight(Platform platform) {
        return platformConfigProperties.getConfig(platform).getPopularityWeight();
    }
}
