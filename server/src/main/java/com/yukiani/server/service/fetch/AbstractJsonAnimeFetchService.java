package com.yukiani.server.service.fetch;

import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.MappingInfo;
import com.yukiani.server.entity.Season;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.List;

/**
 * JSON API 平台的抓取模板：平台实现负责请求和字段提取，这里统一转换为 {@link FetchedMapping}。
 */
public abstract class AbstractJsonAnimeFetchService extends AbstractAnimeFetchService {

    /**
     * 提取开播日期。
     *
     * @return 平台数据中的开播日期；缺失或无效时返回 {@code null}
     */
    protected abstract LocalDate extractStartDate(JsonNode jsonNode);

    /** 提取各语种标题。 */
    protected abstract AnimeTitles extractTitles(JsonNode jsonNode);

    /**
     * 提取封面地址。
     *
     * @return 平台数据中的封面地址；缺失时返回 {@code null}
     */
    protected abstract String extractCoverImage(JsonNode jsonNode);

    /**
     * 提取平台侧 platformId。
     *
     * @return platformId；缺失时返回 {@code null}
     */
    protected abstract String extractPlatformId(JsonNode jsonNode);

    /**
     * 提取平台原始评分。
     *
     * @return 平台原始评分；无有效评分时返回 {@code null}
     */
    protected abstract Double extractRawScore(JsonNode jsonNode);

    /**
     * 提取平台原始热度。
     *
     * @return 平台原始热度；缺失时返回 0
     */
    protected abstract double extractRawPopularity(JsonNode jsonNode);

    /**
     * 提取平台评分人数。
     *
     * @return 评分人数；平台未提供时返回 {@code null}
     */
    protected abstract Long extractRatingCount(JsonNode jsonNode);

    /**
     * 提取平台关注人数。
     *
     * @return 关注人数；平台未提供时返回 {@code null}
     */
    protected abstract Long extractMemberCount(JsonNode jsonNode);

    /** 读取整数；节点缺失或不是数字时返回 {@code null}。 */
    protected static Long longOrNull(JsonNode node) {
        return node.isNumber() ? node.asLong() : null;
    }

    /**
     * 抓取指定年份和季度的全部平台数据。
     *
     * @param season 开播季度；为空时抓取全年
     */
    protected abstract List<JsonNode> fetchMappingJson(int year, Season season);

    /**
     * 按 platformId 抓取单条数据。
     *
     * @return 平台原始数据；平台未返回内容时返回 {@code null}
     */
    protected abstract JsonNode fetchSingleMappingJson(String platformId);

    /**
     * 按关键词搜索平台数据。
     *
     * @return 搜索结果第一页的平台数据；没有结果时为空列表
     */
    protected abstract List<JsonNode> searchMappingJson(String keyword);

    @Override
    protected List<FetchedMapping> fetchMappings(int year, Season season) {
        return fetchMappingJson(year, season).stream()
                .map(this::toFetchedMapping)
                .toList();
    }

    @Override
    protected FetchedMapping fetchSingleMapping(String platformId) {
        JsonNode jsonNode = fetchSingleMappingJson(platformId);
        return jsonNode == null ? null : toFetchedMapping(jsonNode);
    }

    @Override
    protected List<FetchedMapping> searchMappings(String keyword) {
        return searchMappingJson(keyword).stream()
                .map(this::toFetchedMapping)
                .toList();
    }

    /** 用各 extract 方法的结果构造 {@link FetchedMapping}。 */
    FetchedMapping toFetchedMapping(JsonNode jsonNode) {
        MappingInfo info = new MappingInfo(
                extractTitles(jsonNode),
                extractCoverImage(jsonNode),
                extractStartDate(jsonNode)
        );
        return new FetchedMapping(
                extractPlatformId(jsonNode),
                info,
                extractRawScore(jsonNode),
                extractRawPopularity(jsonNode),
                extractRatingCount(jsonNode),
                extractMemberCount(jsonNode)
        );
    }
}
