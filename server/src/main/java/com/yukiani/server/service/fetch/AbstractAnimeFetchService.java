package com.yukiani.server.service.fetch;

import com.yukiani.server.config.PlatformConfig;
import com.yukiani.server.config.PlatformConfigProperties;
import com.yukiani.server.entity.*;
import com.yukiani.server.exception.FetchFailedException;
import com.yukiani.server.service.MappingRepoService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

/**
 * 外部平台动画数据的抓取模板：平台实现负责抓取并解析为 {@link FetchedMapping}，这里负责指标归一化和保存 Mapping。
 */
@Slf4j
public abstract class AbstractAnimeFetchService {

    /**
     * 平台条目解析后的统一结果，用于构造 Mapping。
     *
     * @param platformId  平台侧 platformId；缺失时为 {@code null}
     * @param info        标题、封面和开播日期快照
     * @param rawScore    平台原始评分；无有效评分时为 {@code null}
     * @param ratingCount 平台评分人数；平台未提供时为 {@code null}
     * @param memberCount 平台关注人数；平台未提供时为 {@code null}
     */
    public record FetchedMapping(String platformId, MappingInfo info, Double rawScore,
                                 Long ratingCount, Long memberCount) {
    }

    @Resource
    protected MappingRepoService mappingRepoService;

    @Resource
    protected PlatformConfigProperties platformConfigProperties;

    protected abstract Platform getPlatform();

    /**
     * 按平台先验均值和评分人数对原始评分进行平滑。
     *
     * <p>未配置先验强度时返回原始评分。</p>
     *
     * @param rawScore    平台原始评分
     * @param ratingCount 平台评分人数
     * @return 平滑后的评分；原始评分无效，或启用平滑但缺少平台均值、评分人数时返回 {@code null}
     */
    public Double adjustScore(Double rawScore, Long ratingCount) {
        if (rawScore == null || rawScore <= 0) {
            return null;
        }

        PlatformConfig config = platformConfigProperties.getConfig(getPlatform());
        Double priorStrength = config.getScorePriorStrength();
        if (priorStrength == null || priorStrength <= 0) {
            return rawScore;
        }

        Double scoreMean = config.getScoreMean();
        if (scoreMean == null || ratingCount == null) {
            return null;
        }

        double validCount = Math.max(ratingCount, 0L);
        return (validCount * rawScore + priorStrength * scoreMean)
                / (validCount + priorStrength);
    }

    /**
     * 使用平台均值和标准差将评分映射到以 50 为中心的统一尺度。
     *
     * @return 归一化评分；原始评分无效或未配置有效的均值/标准差时返回 {@code null}
     */
    public Double normalizeScore(Double rawScore) {
        if (rawScore == null || rawScore <= 0) {
            return null;
        }
        PlatformConfig config = platformConfigProperties.getConfig(getPlatform());
        Double mean = config.getScoreMean();
        Double std = config.getScoreStd();
        if (mean == null || std == null || std <= 0) {
            return null;
        }
        double z = (rawScore - mean) / std;
        return 50 + (z * (100 / 6.0));
    }

    /**
     * 使用平台关注人数中位数将关注人数缩放到统一尺度。
     *
     * @param memberCount 平台关注人数
     * @return 热度；关注人数缺失或未配置有效中位数时返回 {@code null}
     */
    public Double normalizePopularity(Long memberCount) {
        if (memberCount == null) {
            return null;
        }
        PlatformConfig config = platformConfigProperties.getConfig(getPlatform());
        Double median = config.getPopularityMedian();
        if (median == null || median <= 0) {
            return null;
        }
        return memberCount / median * 10000;
    }

    /**
     * 抓取并解析指定年份和季度的全部平台条目。
     *
     * @param season 开播季度；为空时抓取全年
     */
    protected abstract List<FetchedMapping> fetchMappings(int year, Season season);

    /**
     * 按 platformId 抓取并解析单个条目。
     *
     * @return 解析结果；平台未返回内容时返回 {@code null}
     */
    protected abstract FetchedMapping fetchSingleMapping(String platformId);

    /**
     * 按关键词搜索并解析平台条目。
     *
     * @return 搜索结果第一页的解析结果；没有结果时为空列表
     */
    protected abstract List<FetchedMapping> searchMappings(String keyword);

    /**
     * 按关键词搜索平台条目，只解析不保存，跳过缺少 platformId 的结果。
     *
     * @throws FetchFailedException 平台请求或数据处理失败时抛出
     */
    public List<FetchedMapping> search(String keyword) {
        try {
            return searchMappings(keyword).stream()
                    .filter(fetched -> fetched.platformId() != null)
                    .toList();
        } catch (WebClientResponseException e) {
            log.warn("Failed to search {} for keyword={}: {} {}",
                    getPlatform(), keyword, e.getStatusCode(), e.getResponseBodyAsString());
            throw new FetchFailedException(getPlatform(), "keyword=" + keyword, e);
        } catch (Exception e) {
            log.error("Unexpected error searching {} for keyword={}: {}",
                    getPlatform(), keyword, e.getMessage());
            throw new FetchFailedException(getPlatform(), "keyword=" + keyword, e);
        }
    }

    /**
     * 从解析结果构造 Mapping 并计算归一化指标，不做校验也不保存。
     *
     * <p>platformId 和开播日期可能为 {@code null}，由调用方按需检查后再保存。</p>
     */
    Mapping buildMapping(FetchedMapping fetched) {
        PlatformKey platformKey = new PlatformKey(getPlatform(), fetched.platformId());
        Mapping mapping = new Mapping(platformKey, fetched.info());
        mapping.setRawScore(fetched.rawScore());
        mapping.setRatingCount(fetched.ratingCount());
        mapping.setMemberCount(fetched.memberCount());
        recalculateMetrics(mapping);
        return mapping;
    }

    /**
     * 使用当前平台配置，从 Mapping 原始指标重新计算归一化指标。
     *
     * @param mapping 与当前抓取服务属于同一平台的 Mapping
     * @throws IllegalArgumentException Mapping 平台与当前抓取服务不一致时抛出
     */
    public void recalculateMetrics(Mapping mapping) {
        if (mapping.getPlatformKey().getPlatform() != getPlatform()) {
            throw new IllegalArgumentException("Mapping 平台与 FetchService 不匹配");
        }

        mapping.setPopularity(normalizePopularity(mapping.getMemberCount()));

        Double adjustedScore = adjustScore(mapping.getRawScore(), mapping.getRatingCount());
        mapping.setNormalizedScore(normalizeScore(adjustedScore));
    }

    /**
     * 抓取并保存指定年份和季度的全部平台 Mapping，缺少 platformId 或开播日期的条目会被跳过。
     *
     * @param season 开播季度；为空时抓取全年
     * @throws FetchFailedException 平台请求或数据处理失败时抛出
     */
    @Transactional
    public void fetchAndSaveMappings(int year, Season season) {
        try {
            List<FetchedMapping> fetchedList = fetchMappings(year, season);
            for (FetchedMapping fetched : fetchedList) {
                Mapping mapping = buildMapping(fetched);
                // 缺少 platformId 或开播日期的条目无法参与主数据关联，不必保存。
                if (mapping.getPlatformKey().getPlatformId() == null || mapping.getMappingInfo().getStartDate() == null) {
                    continue;
                }
                mappingRepoService.saveOrUpdate(mapping);
            }
        } catch (WebClientResponseException e) {
            log.warn("Failed to fetch mappings from {} for year={}, season={}: {} {}",
                    getPlatform(), year, season, e.getStatusCode(), e.getResponseBodyAsString());
            throw new FetchFailedException(getPlatform(),
                    String.format("year=%d, season=%s", year, season), e);
        } catch (Exception e) {
            log.error("Unexpected error fetching mappings from {} for year={}, season={}: {}",
                    getPlatform(), year, season, e.getMessage());
            throw new FetchFailedException(getPlatform(),
                    String.format("year=%d, season=%s", year, season), e);
        }
    }

    /**
     * 抓取并保存指定平台资源；正常返回即表示请求的 Mapping 已保存。
     *
     * <p>开播日期缺失时照常保存，主数据关联流程会自行忽略没有开播日期的 Mapping。</p>
     *
     * @throws FetchFailedException 平台请求失败、返回的 platformId 与请求不一致或数据处理失败时抛出
     */
    @Transactional
    public Mapping fetchAndSaveMapping(String platformId) {
        try {
            FetchedMapping fetched = fetchSingleMapping(platformId);
            if (fetched == null) {
                log.warn("{} returned nothing for platformId={}", getPlatform(), platformId);
                throw new FetchFailedException(getPlatform(), platformId);
            }
            Mapping mapping = buildMapping(fetched);
            // 平台返回其他条目或缺少 platformId 时，保存它并不能更新请求的 Mapping。
            if (!platformId.equals(mapping.getPlatformKey().getPlatformId())) {
                log.warn("{} returned platformId={} for requested platformId={}",
                        getPlatform(), mapping.getPlatformKey().getPlatformId(), platformId);
                throw new FetchFailedException(getPlatform(), platformId);
            }
            return mappingRepoService.saveOrUpdate(mapping);
        } catch (WebClientResponseException e) {
            log.warn("Failed to fetch mapping from {} for platformId={}: {} {}",
                    getPlatform(), platformId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new FetchFailedException(getPlatform(), platformId, e);
        } catch (FetchFailedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error fetching mapping from {} for platformId={}: {}",
                    getPlatform(), platformId, e.getMessage());
            throw new FetchFailedException(getPlatform(), platformId, e);
        }
    }
}
