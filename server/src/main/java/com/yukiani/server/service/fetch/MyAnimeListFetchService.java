package com.yukiani.server.service.fetch;

import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.Season;
import com.yukiani.server.util.RetryUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 通过 MyAnimeList API 抓取动画 Mapping 和指标。
 */
@Service
public class MyAnimeListFetchService extends AbstractJsonAnimeFetchService {

    @Override
    protected Platform getPlatform() {
        return Platform.MyAnimeList;
    }

    @Override
    protected LocalDate extractStartDate(JsonNode jsonNode) {
        String dateStr = jsonNode.path("start_date").asString(null);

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
        JsonNode titleJson = jsonNode.path("alternative_titles");
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleEn(titleJson.path("en").asString(null));
        titles.setTitleNative(titleJson.path("ja").asString(null));
        return titles;
    }

    @Override
    protected String extractCoverImage(JsonNode jsonNode) {
        return jsonNode.path("main_picture").path("large").asString(null);
    }

    @Override
    protected String extractPlatformId(JsonNode jsonNode) {
        return jsonNode.path("id").asString(null);
    }

    @Override
    protected Double extractRawScore(JsonNode jsonNode) {
        double score = jsonNode.path("mean").asDouble();
        if (score <= 0.0) {
            return null;
        }
        return score;
    }

    @Override
    protected double extractRawPopularity(JsonNode jsonNode) {
        return jsonNode.path("num_scoring_users").asDouble();
    }

    @Override
    protected Long extractRatingCount(JsonNode jsonNode) {
        return longOrNull(jsonNode.path("num_scoring_users"));
    }

    @Override
    protected Long extractMemberCount(JsonNode jsonNode) {
        return longOrNull(jsonNode.path("num_list_users"));
    }

    @Override
    protected List<JsonNode> fetchMappingJson(int year, Season season) {
        if (season == null) {
            List<JsonNode> list = new ArrayList<>();
            for (Season s : Season.values()) {
                list.addAll(fetchSeasonMappings(year, s));
            }
            return list;
        }
        return fetchSeasonMappings(year, season);
    }

    private List<JsonNode> fetchSeasonMappings(int year, Season season) {
        List<JsonNode> list = new ArrayList<>();
        for (int i = 0; ; i++) {
            JsonNode page = fetchPage(year, season, i);
            if (page == null) break;

            extractMediaItems(page, list);

            if (!page.path("paging").has("next")) break;
        }
        return list;
    }

    private void extractMediaItems(JsonNode page, List<JsonNode> list) {
        page.path("data").forEach(jsonNode -> {
            JsonNode node = jsonNode.path("node");
            String mediaType = node.path("media_type").asString();
            // 季度和搜索接口也会返回 music 和 pv，此类条目不参与动画主数据聚合。
            if ("music".equals(mediaType) || "pv".equals(mediaType)) {
                return;
            }
            list.add(node);
        });
    }

    @Resource
    WebClient myAnimeListWebClient;

    /** 季度、单条和搜索请求共用的返回字段。 */
    private static final String FIELDS =
            "id,alternative_titles,main_picture,start_date,mean,num_scoring_users,num_list_users,media_type";

    /** MyAnimeList 单次请求的最大记录数。 */
    final int pageSize = 100;

    /** 关键词搜索返回的最大记录数。 */
    final int searchLimit = 20;

    JsonNode fetchPage(int year, Season season, int page) {
        return RetryUtil.executeWithRetry(
                () -> myAnimeListWebClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/anime/season/{year}/{season}")
                                .queryParam("fields", FIELDS)
                                .queryParam("limit", pageSize)
                                .queryParam("offset", page * pageSize)
                                .build(year, season.toLowerName()))
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("MyAnimeList.fetchPage(year=%d, season=%s, page=%d)", year, season, page)
        );
    }

    @Override
    protected JsonNode fetchSingleMappingJson(String platformId) {
        return RetryUtil.executeWithRetry(
                () -> myAnimeListWebClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/anime/{anime_id}")
                                .queryParam("fields", FIELDS)
                                .build(platformId))
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("MyAnimeList.fetchSingle(platformId=%s)", platformId)
        );
    }

    @Override
    protected List<JsonNode> searchMappingJson(String keyword) {
        JsonNode result = RetryUtil.executeWithRetry(
                () -> myAnimeListWebClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/anime")
                                .queryParam("q", "{keyword}")
                                .queryParam("fields", FIELDS)
                                .queryParam("limit", searchLimit)
                                .build(keyword))
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("MyAnimeList.search(keyword=%s)", keyword)
        );

        List<JsonNode> list = new ArrayList<>();
        if (result != null) {
            extractMediaItems(result, list);
        }
        return list;
    }
}
