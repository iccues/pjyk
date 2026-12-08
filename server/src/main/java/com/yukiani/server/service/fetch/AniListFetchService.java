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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 通过 AniList GraphQL API 抓取动画 Mapping 和指标。
 */
@Service
public class AniListFetchService extends AbstractJsonAnimeFetchService {
    @Override
    protected Platform getPlatform() {
        return Platform.AniList;
    }

    @Override
    protected LocalDate extractStartDate(JsonNode jsonNode) {
        JsonNode date = jsonNode.path("startDate");
        if (date.isMissingNode() || date.isNull()) {
            return null;
        }

        int year = date.path("year").asInt();
        int month = date.path("month").asInt();
        int day = date.path("day").asInt();

        if (year <= 0 || month <= 0 || day <= 0) {
            return null;
        }

        try {
            return LocalDate.of(year, month, day);
        } catch (java.time.DateTimeException e) {
            return null;
        }
    }

    @Override
    protected AnimeTitles extractTitles(JsonNode jsonNode) {
        JsonNode titleJson = jsonNode.path("title");
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative(titleJson.path("native").asString(null));
        titles.setTitleRomaji(titleJson.path("romaji").asString(null));
        titles.setTitleEn(titleJson.path("english").asString(null));
        return titles;
    }

    @Override
    protected String extractCoverImage(JsonNode jsonNode) {
        return jsonNode.path("coverImage").path("extraLarge").asString(null);
    }

    @Override
    protected String extractPlatformId(JsonNode jsonNode) {
        return jsonNode.path("id").asString(null);
    }

    @Override
    protected Double extractRawScore(JsonNode jsonNode) {
        double score = jsonNode.path("averageScore").asDouble();
        if (score <= 0.0) {
            return null;
        }
        return score;
    }

    @Override
    protected double extractRawPopularity(JsonNode jsonNode) {
        return jsonNode.path("popularity").asDouble();
    }

    @Override
    protected Long extractRatingCount(JsonNode jsonNode) {
        JsonNode distribution = jsonNode.path("stats").path("scoreDistribution");
        if (!distribution.isArray()) {
            return null;
        }
        // 各分数段人数之和
        long total = 0;
        for (JsonNode bucket : distribution) {
            total += bucket.path("amount").asLong(0);
        }
        return total;
    }

    @Override
    protected Long extractMemberCount(JsonNode jsonNode) {
        return longOrNull(jsonNode.path("popularity"));
    }

    @Override
    protected List<JsonNode> fetchMappingJson(int year, Season season) {
        List<JsonNode> list = new ArrayList<>();
        for (int i = 1; ; i++) {
            JsonNode page = fetchPage(year, season, i);
            if (page == null) break;

            page.path("media").forEach(list::add);

            if(!page.path("pageInfo").path("hasNextPage").asBoolean()) break;
        }
        return list;
    }

    @Resource
    WebClient aniListWebClient;

    /** 季度、单条和搜索查询共用的 Media 字段。 */
    private static final String MEDIA_FIELDS = """
            id
            title {
              romaji
              english
              native
            }
            coverImage {
              extraLarge
              large
              medium
              color
            }
            averageScore
            popularity
            stats {
              scoreDistribution {
                amount
              }
            }
            startDate {
              year
              month
              day
            }
            idMal
            seasonYear
            season
            """;

    /** 关键词搜索返回的最大记录数。 */
    final int searchLimit = 20;

    JsonNode fetchPage(int year, Season season, int page) {
        String query = """
                query ($seasonYear: Int, $season: MediaSeason, $page: Int) {
                  Page(page: $page) {
                    pageInfo {
                      hasNextPage
                    }
                    media(seasonYear: $seasonYear, season: $season, type: ANIME, isAdult: false) {
                      %s
                    }
                  }
                }""".formatted(MEDIA_FIELDS);

        Map<String, Object> variables = season != null
                ? Map.of("seasonYear", year, "page", page, "season", season.name())
                : Map.of("seasonYear", year, "page", page);

        Map<String, Object> requestBody = Map.of(
                "query", query,
                "variables", variables
        );

        var result = RetryUtil.executeWithRetry(
                () -> aniListWebClient.post()
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("AniList.fetchPage(year=%d, season=%s, page=%d)", year, season, page)
        );

        if (result == null) {
            return null;
        }

        return result.path("data").path("Page");
    }

    @Override
    protected JsonNode fetchSingleMappingJson(String platformId) {
        String query = """
                query ($id: Int) {
                  Media(id: $id, type: ANIME) {
                    %s
                  }
                }""".formatted(MEDIA_FIELDS);

        Map<String, Object> variables = Map.of("id", Integer.parseInt(platformId));

        Map<String, Object> requestBody = Map.of(
                "query", query,
                "variables", variables
        );

        var result = RetryUtil.executeWithRetry(
                () -> aniListWebClient.post()
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("AniList.fetchSingle(platformId=%s)", platformId)
        );

        if (result == null) {
            return null;
        }

        return result.path("data").path("Media");
    }

    @Override
    protected List<JsonNode> searchMappingJson(String keyword) {
        String query = """
                query ($search: String, $perPage: Int) {
                  Page(perPage: $perPage) {
                    media(search: $search, type: ANIME, isAdult: false) {
                      %s
                    }
                  }
                }""".formatted(MEDIA_FIELDS);

        Map<String, Object> requestBody = Map.of(
                "query", query,
                "variables", Map.of("search", keyword, "perPage", searchLimit)
        );

        JsonNode result = RetryUtil.executeWithRetry(
                () -> aniListWebClient.post()
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block(),
                String.format("AniList.search(keyword=%s)", keyword)
        );

        List<JsonNode> list = new ArrayList<>();
        if (result != null) {
            result.path("data").path("Page").path("media").forEach(list::add);
        }
        return list;
    }
}
