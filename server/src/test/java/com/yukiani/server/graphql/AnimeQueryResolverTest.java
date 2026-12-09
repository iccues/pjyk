package com.yukiani.server.graphql;

import com.yukiani.server.entity.Anime;
import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.PlatformKey;
import com.yukiani.server.entity.ReviewStatus;
import com.yukiani.server.repo.AnimeRepository;
import com.yukiani.server.repo.MappingRepository;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.Instant;
import java.util.Map;
import tools.jackson.databind.ObjectMapper;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.MappingMetricHistory;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.repo.MappingMetricHistoryRepository;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AnimeQueryResolver 集成测试。
 * 通过 Spring GraphQL 的 HTTP 端点（POST /graphql）发送查询，验证响应数据。
 */
@SpringBootTest
@AutoConfigureMockMvc
public class AnimeQueryResolverTest {

    private static final String GRAPHQL_PATH = "/graphql";

    @Resource
    private MockMvc mockMvc;

    @Resource
    private AnimeRepository animeRepository;

    @Resource
    private MappingRepository mappingRepository;

    @Resource
    private MappingMetricHistoryRepository historyRepository;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    public void registerH2Functions() {
        jdbcTemplate.execute("""
                CREATE ALIAS IF NOT EXISTS WORD_SIMILARITY FOR
                "com.yukiani.server.graphql.AnimeQueryResolverTest.wordSimilarity"
                """);
    }

    @AfterEach
    public void cleanup() {
        historyRepository.deleteAll();
        mappingRepository.deleteAll();
        animeRepository.deleteAll();
    }

    // ============ animeList query 基本测试 ============

    @Test
    public void testAnimeList_EmptyDatabase() throws Exception {
        String query = """
                {
                  "query": "{ animeList { content { animeId } pageInfo { totalElements } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content").isArray())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(0)))
                .andExpect(jsonPath("$.data.animeList.pageInfo.totalElements").value(0));
    }

    @Test
    public void testAnimeList_ReturnsSavedAnime() throws Exception {
        Anime anime = createAndSaveAnime("進撃の巨人", LocalDate.of(2024, 1, 15), 9.0, 80000.0);
        Mapping mapping = new Mapping(new PlatformKey(Platform.AniList, "16498"), null);
        anime.addMapping(mapping);
        mappingRepository.save(mapping);

        String query = """
                {
                  "query": "{ animeList { content { animeId title { titleNative } coverImage startDate averageScore popularity mappings { platformKey { platform platformId } } } pageInfo { totalElements totalPages size number } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(1)))
                .andExpect(jsonPath("$.data.animeList.content[0].animeId")
                        .value(anime.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.animeList.content[0].title.titleNative")
                        .value("進撃の巨人"))
                .andExpect(jsonPath("$.data.animeList.content[0].coverImage")
                        .value("https://example.com/cover.jpg"))
                .andExpect(jsonPath("$.data.animeList.content[0].startDate")
                        .value("2024-01-15"))
                .andExpect(jsonPath("$.data.animeList.content[0].averageScore")
                        .value(9.0))
                .andExpect(jsonPath("$.data.animeList.content[0].mappings", hasSize(1)))
                .andExpect(jsonPath("$.data.animeList.content[0].mappings[0].platformKey.platform")
                        .value("AniList"))
                .andExpect(jsonPath("$.data.animeList.content[0].mappings[0].platformKey.platformId")
                        .value("16498"))
                .andExpect(jsonPath("$.data.animeList.pageInfo.totalElements").value(1))
                .andExpect(jsonPath("$.data.animeList.pageInfo.totalPages").value(1));
    }

    // ============ 过滤参数测试 ============

    @Test
    public void testAnimeList_FilterByYear() throws Exception {
        createAndSaveAnime("2024动画", LocalDate.of(2024, 4, 15), 8.0, 10000.0);
        createAndSaveAnime("2023动画", LocalDate.of(2023, 4, 15), 7.5, 9000.0);

        String query = """
                {
                  "query": "{ animeList(year: 2024) { content { title { titleNative } } pageInfo { totalElements } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(1)))
                .andExpect(jsonPath("$.data.animeList.content[0].title.titleNative")
                        .value("2024动画"))
                .andExpect(jsonPath("$.data.animeList.pageInfo.totalElements").value(1));
    }

    @Test
    public void testAnimeList_FilterBySeason_Spring() throws Exception {
        // 春季：4~6月
        createAndSaveAnime("春季动画", LocalDate.of(2024, 4, 1), 8.0, 10000.0);
        // 夏季：7~9月
        createAndSaveAnime("夏季动画", LocalDate.of(2024, 7, 1), 7.0, 9000.0);

        String query = """
                {
                  "query": "{ animeList(year: 2024, season: SPRING) { content { title { titleNative } } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(1)))
                .andExpect(jsonPath("$.data.animeList.content[0].title.titleNative")
                        .value("春季动画"));
    }

    @Test
    public void testAnimeList_FilterBySeason_Winter() throws Exception {
        // 冬季：1~3月
        createAndSaveAnime("冬季动画", LocalDate.of(2024, 1, 10), 8.0, 10000.0);
        createAndSaveAnime("春季动画", LocalDate.of(2024, 5, 10), 7.0, 9000.0);

        String query = """
                {
                  "query": "{ animeList(year: 2024, season: WINTER) { content { title { titleNative } } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(1)))
                .andExpect(jsonPath("$.data.animeList.content[0].title.titleNative")
                        .value("冬季动画"));
    }

    // ============ 搜索测试 ============

    @Test
    public void testAnimeListBySearch_FilterByKeyword() throws Exception {
        createAndSaveAnime("进击的巨人", LocalDate.of(2024, 1, 15), 9.0, 80000.0);
        createAndSaveAnime("孤独摇滚", LocalDate.of(2024, 4, 2), 8.5, 50000.0);

        String query = """
                {
                  "query": "{ animeListBySearch(keyword: \\"进击\\") { content { title { titleNative } } pageInfo { totalElements } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeListBySearch.content", hasSize(1)))
                .andExpect(jsonPath("$.data.animeListBySearch.content[0].title.titleNative")
                        .value("进击的巨人"))
                .andExpect(jsonPath("$.data.animeListBySearch.pageInfo.totalElements").value(1));
    }

    @Test
    public void testAnimeListBySearch_BlankKeywordReturnsEmptyPage() throws Exception {
        createAndSaveAnime("进击的巨人", LocalDate.of(2024, 1, 15), 9.0, 80000.0);

        String query = """
                {
                  "query": "{ animeListBySearch(keyword: \\"   \\") { content { animeId } pageInfo { totalElements totalPages } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeListBySearch.content", hasSize(0)))
                .andExpect(jsonPath("$.data.animeListBySearch.pageInfo.totalElements").value(0))
                .andExpect(jsonPath("$.data.animeListBySearch.pageInfo.totalPages").value(1));
    }

    @Test
    public void testAnimeListBySearch_Pagination_UsesAnimeIdToBreakSimilarityTies() throws Exception {
        Anime anime1 = createAndSaveAnime("搜索动画1", LocalDate.of(2024, 4, 1), 8.0, 1000.0);
        Anime anime2 = createAndSaveAnime("搜索动画2", LocalDate.of(2024, 4, 2), 8.0, 1000.0);
        Anime anime3 = createAndSaveAnime("搜索动画3", LocalDate.of(2024, 4, 3), 8.0, 1000.0);
        Anime anime4 = createAndSaveAnime("搜索动画4", LocalDate.of(2024, 4, 4), 8.0, 1000.0);

        String query = """
                {
                  "query": "{ firstPage: animeListBySearch(keyword: \\"搜索\\", pageNumber: 0, pageSize: 2) { content { animeId } } secondPage: animeListBySearch(keyword: \\"搜索\\", pageNumber: 1, pageSize: 2) { content { animeId } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.firstPage.content", hasSize(2)))
                .andExpect(jsonPath("$.data.firstPage.content[0].animeId")
                        .value(anime1.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.firstPage.content[1].animeId")
                        .value(anime2.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.secondPage.content", hasSize(2)))
                .andExpect(jsonPath("$.data.secondPage.content[0].animeId")
                        .value(anime3.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.secondPage.content[1].animeId")
                        .value(anime4.getAnimeId().toString()));
    }

    // ============ 排序测试 ============

    @Test
    public void testAnimeList_SortByScore_Descending() throws Exception {
        createAndSaveAnime("低分动画", LocalDate.of(2024, 4, 1), 5.0, 1000.0);
        createAndSaveAnime("高分动画", LocalDate.of(2024, 4, 2), 9.5, 500.0);
        createAndSaveAnime("中分动画", LocalDate.of(2024, 4, 3), 7.0, 2000.0);

        String query = """
                {
                  "query": "{ animeList(sortBy: SCORE) { content { title { titleNative } averageScore } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(3)))
                // 按分数降序，第一个应该是高分
                .andExpect(jsonPath("$.data.animeList.content[0].title.titleNative")
                        .value("高分动画"))
                .andExpect(jsonPath("$.data.animeList.content[2].title.titleNative")
                        .value("低分动画"));
    }

    @Test
    public void testAnimeList_SortByPopularity_Descending() throws Exception {
        createAndSaveAnime("低人气动画", LocalDate.of(2024, 4, 1), 8.0, 100.0);
        createAndSaveAnime("高人气动画", LocalDate.of(2024, 4, 2), 6.0, 99999.0);

        String query = """
                {
                  "query": "{ animeList(sortBy: POPULARITY) { content { title { titleNative } popularity } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(2)))
                .andExpect(jsonPath("$.data.animeList.content[0].title.titleNative")
                        .value("高人气动画"));
    }

    // ============ 分页测试 ============

    @Test
    public void testAnimeList_Pagination_FirstPage() throws Exception {
        for (int i = 1; i <= 5; i++) {
            createAndSaveAnime("动画" + i, LocalDate.of(2024, 4, i), (double) i, (double) (i * 1000));
        }

        String query = """
                {
                  "query": "{ animeList(pageNumber: 0, pageSize: 2) { content { title { titleNative } } pageInfo { size number totalElements totalPages } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(2)))
                .andExpect(jsonPath("$.data.animeList.pageInfo.size").value(2))
                .andExpect(jsonPath("$.data.animeList.pageInfo.number").value(0))
                .andExpect(jsonPath("$.data.animeList.pageInfo.totalElements").value(5))
                .andExpect(jsonPath("$.data.animeList.pageInfo.totalPages").value(3));
    }

    @Test
    public void testAnimeList_Pagination_SecondPage() throws Exception {
        for (int i = 1; i <= 5; i++) {
            createAndSaveAnime("动画" + i, LocalDate.of(2024, 4, 1), (double) i, (double) (i * 1000));
        }

        String query = """
                {
                  "query": "{ animeList(pageNumber: 1, pageSize: 2, sortBy: SCORE) { content { title { titleNative } } pageInfo { number } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.animeList.content", hasSize(2)))
                .andExpect(jsonPath("$.data.animeList.pageInfo.number").value(1));
    }

    @Test
    public void testAnimeList_Pagination_UsesAnimeIdToBreakScoreTies() throws Exception {
        Anime anime1 = createAndSaveAnime("动画1", LocalDate.of(2024, 4, 1), 8.0, 1000.0);
        Anime anime2 = createAndSaveAnime("动画2", LocalDate.of(2024, 4, 2), 8.0, 1000.0);
        Anime anime3 = createAndSaveAnime("动画3", LocalDate.of(2024, 4, 3), 8.0, 1000.0);
        Anime anime4 = createAndSaveAnime("动画4", LocalDate.of(2024, 4, 4), 8.0, 1000.0);

        String query = """
                {
                  "query": "{ firstPage: animeList(pageNumber: 0, pageSize: 2, sortBy: SCORE) { content { animeId } } secondPage: animeList(pageNumber: 1, pageSize: 2, sortBy: SCORE) { content { animeId } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.firstPage.content", hasSize(2)))
                .andExpect(jsonPath("$.data.firstPage.content[0].animeId")
                        .value(anime1.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.firstPage.content[1].animeId")
                        .value(anime2.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.secondPage.content", hasSize(2)))
                .andExpect(jsonPath("$.data.secondPage.content[0].animeId")
                        .value(anime3.getAnimeId().toString()))
                .andExpect(jsonPath("$.data.secondPage.content[1].animeId")
                        .value(anime4.getAnimeId().toString()));
    }

    // ============ 字段转换验证 ============

    @Test
    public void testAnimeList_AnimeIdIsString() throws Exception {
        createAndSaveAnime("ID转换测试", LocalDate.of(2024, 1, 1), 8.0, 5000.0);

        String query = """
                {
                  "query": "{ animeList { content { animeId } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                // animeId 在 GraphQL 中为 ID 类型（序列化后是字符串，不是数字）
                .andExpect(jsonPath("$.data.animeList.content[0].animeId").isString());
    }

    @Test
    public void testAnimeList_StartDateFormat() throws Exception {
        createAndSaveAnime("日期格式测试", LocalDate.of(2024, 12, 31), 8.0, 5000.0);

        String query = """
                {
                  "query": "{ animeList { content { startDate } } }"
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                // startDate 应该是 ISO 格式字符串
                .andExpect(jsonPath("$.data.animeList.content[0].startDate").value("2024-12-31"));
    }

    @Test
    public void testMetricHistoryObservationsAndMissingValues() throws Exception {
        Anime anime = createAndSaveAnime("历史测试", LocalDate.of(2024, 1, 1), null, null);
        Mapping mapping = new Mapping();
        mapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "history-test"));
        mapping.setUpdateTime(Instant.now());
        mapping.setAnime(anime);
        mappingRepository.save(mapping);
        historyRepository.save(new MappingMetricHistory(new PlatformKey(Platform.MyAnimeList, "history-test"), 7.0, 25000L, 25000L,
                Instant.parse("2024-01-01T00:00:00Z")));
        historyRepository.save(new MappingMetricHistory(new PlatformKey(Platform.MyAnimeList, "history-test"), null, null, null,
                Instant.parse("2024-01-03T00:00:00Z")));
        String query = """
                { anime(animeId: "%s") {
                    metricHistory(from: "2024-01-01", to: "2024-01-04") { date averageScore popularity }
                    metricAt(at: "2024-01-02") { date averageScore popularity }
                    absent: metricAt(at: "2023-12-31") { date }
                    future: metricAt(at: "2099-01-01") { date popularity }
                    gap: metricHistory(from: "2024-01-02", to: "2024-01-02") { date }
                    mappings {
                        metricHistory(from: "2024-01-01", to: "2024-01-04") { date rawScore }
                        metricAt(at: "2024-01-02") { date rawScore normalizedScore }
                        absent: metricAt(at: "2023-12-31") { date }
                    }
                } }
                """.formatted(anime.getAnimeId());
        mockMvc.perform(post(GRAPHQL_PATH).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.anime.metricHistory", hasSize(2)))
                .andExpect(jsonPath("$.data.anime.metricHistory[1].date").value("2024-01-03"))
                .andExpect(jsonPath("$.data.anime.metricHistory[1].averageScore").value(nullValue()))
                .andExpect(jsonPath("$.data.anime.metricHistory[1].popularity").value(nullValue()))
                .andExpect(jsonPath("$.data.anime.metricAt.date").value("2024-01-01"))
                .andExpect(jsonPath("$.data.anime.metricAt.averageScore").value(70.0))
                .andExpect(jsonPath("$.data.anime.metricAt.popularity").value(closeTo(10000.0, 0.0001)))
                .andExpect(jsonPath("$.data.anime.absent").value(nullValue()))
                .andExpect(jsonPath("$.data.anime.future.date").value("2024-01-03"))
                .andExpect(jsonPath("$.data.anime.future.popularity").value(nullValue()))
                .andExpect(jsonPath("$.data.anime.gap", hasSize(0)))
                .andExpect(jsonPath("$.data.anime.mappings[0].metricHistory", hasSize(2)))
                .andExpect(jsonPath("$.data.anime.mappings[0].metricAt.date").value("2024-01-01"))
                .andExpect(jsonPath("$.data.anime.mappings[0].metricAt.normalizedScore").value(70.0))
                .andExpect(jsonPath("$.data.anime.mappings[0].absent").value(nullValue()));
    }

    @Test
    public void testMetricHistoryInvalidArgumentsReturnBadRequestError() throws Exception {
        Anime anime = createAndSaveAnime("参数校验测试", LocalDate.of(2024, 1, 1), 8.0, 5000.0);
        String query = """
                { anime(animeId: "%s") {
                    invalidDate: metricAt(at: "not-a-date") { date }
                    rangeTooLong: metricHistory(from: "2024-01-01", to: "2024-05-01") { date }
                } }
                """.formatted(anime.getAnimeId());

        mockMvc.perform(post(GRAPHQL_PATH).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[0].message").value("参数 at 不是合法的 ISO 日期: not-a-date"))
                .andExpect(jsonPath("$.errors[0].extensions.classification").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.errors[1].message").value("查询区间最多包含 90 天"))
                .andExpect(jsonPath("$.errors[1].extensions.classification").value("BAD_REQUEST"));
    }

    @Test
    public void testAnimeInvalidOrMissingIdReturnsNotFoundError() throws Exception {
        String query = """
                {
                    invalid: anime(animeId: "abc") { animeId }
                    missing: anime(animeId: "999999") { animeId }
                }
                """;

        mockMvc.perform(post(GRAPHQL_PATH).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("query", query))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.invalid").value(nullValue()))
                .andExpect(jsonPath("$.data.missing").value(nullValue()))
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[*].extensions.classification", everyItem(is("NOT_FOUND"))));
    }

    // ============ 辅助方法 ============

    private Anime createAndSaveAnime(String titleNative, LocalDate startDate,
                                     Double averageScore, Double popularity) {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative(titleNative);

        Anime anime = new Anime();
        anime.setTitle(titles);
        anime.setCoverImage("https://example.com/cover.jpg");
        anime.setStartDate(startDate);
        anime.setAverageScore(averageScore);
        anime.setPopularity(popularity);
        anime.setReviewStatus(ReviewStatus.APPROVED);

        return animeRepository.save(anime);
    }

    public static Float wordSimilarity(String left, String right) {
        if (left == null || right == null) return 0.0f;

        String normalizedLeft = left.trim().toLowerCase();
        String normalizedRight = right.trim().toLowerCase();
        if (normalizedLeft.isEmpty() || normalizedRight.isEmpty()) return 0.0f;

        return normalizedRight.contains(normalizedLeft) || normalizedLeft.contains(normalizedRight)
                ? 1.0f
                : 0.0f;
    }
}
