package com.yukiani.server.service.fetch;

import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.LocalDateRange;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.Season;
import com.yukiani.server.service.SeasonService;
import com.yukiani.server.util.RetryUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 通过 Bangumi API 抓取动画 Mapping 和指标。
 */
@Service
public class BangumiFetchService extends AbstractJsonAnimeFetchService {
    @Override
    protected Platform getPlatform() {
        return Platform.Bangumi;
    }

    @Override
    protected LocalDate extractStartDate(JsonNode jsonNode) {
        String dateStr = jsonNode.path("date").asString(null);

        if (dateStr == null || dateStr.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    @Override
    protected AnimeTitles extractTitles(JsonNode jsonNode) {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative(jsonNode.path("name").asString(null));
        titles.setTitleCn(jsonNode.path("name_cn").asString(null));
        return titles;
    }

    @Override
    protected String extractCoverImage(JsonNode jsonNode) {
        return jsonNode.path("images").path("common").asString(null);
    }

    @Override
    protected String extractPlatformId(JsonNode jsonNode) {
        return jsonNode.path("id").asString(null);
    }

    @Override
    protected Double extractRawScore(JsonNode jsonNode) {
        double score = jsonNode.path("rating").path("score").asDouble();
        if (score <= 0.0) {
            return null;
        }
        return score;
    }

    @Override
    protected double extractRawPopularity(JsonNode jsonNode) {
        return jsonNode.path("rating").path("total").asDouble();
    }

    @Override
    protected Long extractRatingCount(JsonNode jsonNode) {
        return longOrNull(jsonNode.path("rating").path("total"));
    }

    @Override
    protected Long extractMemberCount(JsonNode jsonNode) {
        JsonNode collection = jsonNode.path("collection");
        if (!collection.isObject()) {
            return null;
        }
        // 想看、看过、在看、搁置、抛弃人数之和
        return Stream.of("wish", "collect", "doing", "on_hold", "dropped")
                .mapToLong(status -> collection.path(status).asLong(0))
                .sum();
    }

    @Override
    protected List<JsonNode> fetchMappingJson(int year, Season season) {
        LocalDateRange range = seasonService.getStartDateRange(year, season);
        List<JsonNode> list = new ArrayList<>();
        // 与榜单查询范围一致，日期递增同时处理冬季和全年抓取的跨年月份。
        for (LocalDate month = range.start(); month.isBefore(range.end()); month = month.plusMonths(1)) {
            list.addAll(fetchMonthMappings(month.getYear(), month.getMonthValue()));
        }
        return list;
    }

    private List<JsonNode> fetchMonthMappings(int year, int month) {
        JsonNode firstPage = fetchPage(year, month, 0);
        if (firstPage == null) {
            return new ArrayList<>();
        }

        List<JsonNode> list = new ArrayList<>();
        firstPage.path("data").forEach(list::add);

        int total = firstPage.path("total").asInt();
        int totalPage = (total + pageSize - 1) / pageSize;

        for (int i = 1; i < totalPage; i++) {
            JsonNode page = fetchPage(year, month, i);
            page.path("data").forEach(list::add);
        }

        return list;
    }

    @Resource
    WebClient bangumiWebClient;

    @Resource
    SeasonService seasonService;

    /** Bangumi 单次请求的最大记录数。 */
    final int pageSize = 50;

    JsonNode fetchPage(int year, int month, int page) {
        Map<String, Object> queryParams = Map.of(
                "year", year, "month", month, "limit", pageSize, "offset", page * pageSize);

        return RetryUtil.executeWithRetry(
                () -> bangumiWebClient.get()
                        .uri(uriBuilder -> {
                            uriBuilder.path("/subjects").queryParam("type", 2);
                            queryParams.forEach(uriBuilder::queryParam);
                            return uriBuilder.build();
                        })
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("Bangumi.fetchPage(year=%d, month=%s, page=%d)", year, month, page)
        );
    }

    @Override
    protected JsonNode fetchSingleMappingJson(String platformId) {
        return RetryUtil.executeWithRetry(
                () -> bangumiWebClient.get()
                        .uri("/subjects/{id}", platformId)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("Bangumi.fetchSingle(platformId=%s)", platformId)
        );
    }

    /** 关键词搜索返回的最大记录数。 */
    final int searchLimit = 20;

    @Override
    protected List<JsonNode> searchMappingJson(String keyword) {
        // 只搜索动画条目
        Map<String, Object> body = Map.of(
                "keyword", keyword,
                "filter", Map.of("type", List.of(2)));

        JsonNode result = RetryUtil.executeWithRetry(
                () -> bangumiWebClient.post()
                        .uri(uriBuilder -> uriBuilder.path("/search/subjects")
                                .queryParam("limit", searchLimit)
                                .build())
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("Bangumi.search(keyword=%s)", keyword)
        );

        List<JsonNode> list = new ArrayList<>();
        if (result != null) {
            result.path("data").forEach(list::add);
        }
        return list;
    }
}
