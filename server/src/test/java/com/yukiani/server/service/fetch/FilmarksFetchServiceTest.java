package com.yukiani.server.service.fetch;

import com.yukiani.server.config.PlatformConfig;
import com.yukiani.server.config.PlatformConfigProperties;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.Season;
import com.yukiani.server.exception.FetchFailedException;
import com.yukiani.server.service.MappingRepoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FilmarksFetchServiceTest {

    @Mock
    private MappingRepoService mappingRepoService;

    private FilmarksFetchService service;

    @BeforeEach
    void setUp() {
        service = new FilmarksFetchService();
        service.requestInterval = Duration.ZERO;
        service.objectMapper = new ObjectMapper();
        service.mappingRepoService = mappingRepoService;

        PlatformConfig filmarksConfig = new PlatformConfig();
        filmarksConfig.setScoreWeight(1);
        filmarksConfig.setPopularityWeight(1);
        filmarksConfig.setScoreMean(3.8);
        filmarksConfig.setScoreStd(0.4);
        filmarksConfig.setPopularityMedian(10000.0);

        PlatformConfigProperties configProperties = new PlatformConfigProperties();
        configProperties.setFilmarks(filmarksConfig);
        service.platformConfigProperties = configProperties;

        service.filmarksWebClient = WebClient.builder()
                .baseUrl("https://filmarks.com")
                .exchangeFunction(request -> {
                    String html = routeHtml(request.url().toString());
                    return Mono.just(ClientResponse.create(HttpStatus.OK)
                            .header("Content-Type", "text/html; charset=utf-8")
                            .body(html)
                            .build());
                })
                .build();

        lenient().when(mappingRepoService.saveOrUpdate(any(Mapping.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static String routeHtml(String url) {
        return switch (url) {
            case "https://filmarks.com/animes/3844/6185" -> detailPage(
                    "\"anime_series_id\":3844,\"anime_season_id\":6185", "\"anime_series_id\":3844,\"anime_season_id\":9999",
                    "葬送のフリーレン 第2期", "https://example.com/frieren2.jpg", "公開日：2026年01月16日", "4.3", 16704, 10450);
            case "https://filmarks.com/animes/5148/7040" -> detailPage(
                    "\"anime_series_id\":5148,\"anime_season_id\":7040", "\"anime_series_id\":3844,\"anime_season_id\":6185",
                    "ひらやすみ", "https://example.com/hirayasumi.jpg", "公開日：2027年01月", "-", 12, 340);
            case "https://filmarks.com/movies/114872" -> detailPage(
                    "\"movie_id\":114872", "\"movie_id\":99999",
                    "ルックバック", "https://example.com/lookback.jpg", "上映日：2024年06月28日", "4.1", 193349, 74542);
            case "https://filmarks.com/movies/132152" -> detailPage(
                    "\"movie_id\":132152", "\"movie_id\":99999",
                    "名探偵コナン ふたりの名探偵（シャーロック）", "https://example.com/conan2027.jpg", "上映日：2027年04月16日", "-", 6, 3106);
            case "https://filmarks.com/animes/3844/1" -> "<html>Access denied</html>";
            // 返回了其他作品的详情页
            case "https://filmarks.com/animes/3844/2" -> detailPage(
                    "\"anime_series_id\":3844,\"anime_season_id\":6185", "\"anime_series_id\":3844,\"anime_season_id\":2",
                    "葬送のフリーレン 第2期", "https://example.com/frieren2.jpg", "公開日：2026年01月16日", "4.3", 16704, 10450);
            case "https://filmarks.com/list-anime/release_year/2025/1" ->
                    listCard(3964, 5997, "薬屋のひとりごと 第2期", "2025年01月10日", "4.1", 21819, 8828)
                            + listCard(362, 5879, "未定作品", "2025年01月", "3.1", 4, 20)
                            + "<a rel='next' href='/list-anime/release_year/2025/1?page=2'>2</a>";
            case "https://filmarks.com/list-anime/release_year/2025/1?page=2" ->
                    listCard(4083, 5525, "メダリスト", "2025年01月05日", "4.2", 13571, 6975)
                            + "<div class='js-cassette'>无 ID 卡片</div>";
            case "https://filmarks.com/list-anime/release_year/2025" ->
                    listCard(3964, 5997, "薬屋のひとりごと 第2期", "2025年01月10日", "4.1", 21819, 8828)
                            + listCard(1001, 2001, "春番", "2025年04月02日", "3.9", 500, 300)
                            + "<a rel='next' href='/list-anime/release_year/2025?page=2'>2</a>";
            case "https://filmarks.com/list-anime/release_year/2025?page=2" ->
                    listCard(1002, 2002, "夏番", "2025年07月03日", "-", 10, 90)
                            + listCard(1003, 2003, "秋番", "2025年10月04日", "4.0", 800, 400);
            // 关键词：薬屋のひとりごと
            case "https://filmarks.com/search/animes?q=%E8%96%AC%E5%B1%8B%E3%81%AE%E3%81%B2%E3%81%A8%E3%82%8A%E3%81%94%E3%81%A8" ->
                    listCard(3964, 5360, "薬屋のひとりごと 第1期", "2023年10月21日", "4.2", 41532, 9000)
                            + "<div class='js-cassette'>无 ID 卡片</div>"
                            + listCard(3964, 5997, "薬屋のひとりごと 第2期", "2025年01月10日", "4.1", 21819, 8828);
            case "https://filmarks.com/search/movies?q=%E8%96%AC%E5%B1%8B%E3%81%AE%E3%81%B2%E3%81%A8%E3%82%8A%E3%81%94%E3%81%A8" ->
                    movieCard(125549, "劇場版 薬屋のひとりごと 亡妃の秘宝", "2026年12月11日", "-", 43, 100, "/list/genre/61")
                            + movieCard(74666, "台湾、独り言", "2017年03月04日", "3.5", 162, 50, "/list/genre/12");
            // 关键词：A&B，结果为空
            case "https://filmarks.com/search/animes?q=A%26B",
                 "https://filmarks.com/search/movies?q=A%26B" -> "<html>該当する作品はありません</html>";
            default -> throw new AssertionError("意外的请求 URL: " + url);
        };
    }

    private static String listCard(int seriesId, int seasonId, String title, String date, String score, int marks, int clips) {
        return """
                <div class="js-cassette"
                     data-mark='{"anime_series_id":%d,"anime_season_id":%d,"count":%d}'
                     data-clip='{"anime_series_id":%d,"anime_season_id":%d,"count":%d}'>
                  <div class="p-content-cassette__jacket"><img src="https://example.com/thumb.jpg"></div>
                  <h3 class="p-content-cassette__title">%s</h3>
                  <h4 class="p-content-cassette__other-info-title">公開日：</h4><span>%s</span>
                  <div class="p-content-cassette__rate"><div class="c-rating__score">%s</div></div>
                  <a href="/animes/%d/%d">詳しい情報を見る</a>
                  <div class="p-content-cassette__reviews"><div class="c-rating__score">5.0</div></div>
                </div>
                """.formatted(seriesId, seasonId, marks, seriesId, seasonId, clips, title, date, score, seriesId, seasonId);
    }

    /** 生成电影搜索结果卡片，genreHref 为卡片中的类型链接。 */
    private static String movieCard(int movieId, String title, String date, String score, int marks, int clips,
                                    String genreHref) {
        return """
                <div class="js-cassette"
                     data-mark='{"movie_id":%d,"count":%d}'
                     data-clip='{"movie_id":%d,"count":%d}'>
                  <div class="p-content-cassette__jacket"><img src="https://example.com/movie-thumb.jpg"></div>
                  <h3 class="p-content-cassette__title">%s</h3>
                  <h4 class="p-content-cassette__other-info-title">上映日：</h4><span>%s</span>
                  <h4 class="p-content-cassette__genre-title">ジャンル：</h4><a href="%s">ジャンル</a>
                  <div class="p-content-cassette__rate"><div class="c-rating__score">%s</div></div>
                </div>
                """.formatted(movieId, marks, movieId, clips, title, date, genreHref, score);
    }

    /** 生成详情页：其他作品的按钮在前，头部区域只有当前作品的按钮。 */
    private static String detailPage(String ids, String otherIds, String title, String poster,
                                     String dateInfo, String score, int marks, int clips) {
        return """
                <div class="p-sidebar">
                  <div class="js-btn-mark" data-mark='{%s,"count":7}'></div>
                  <div class="js-btn-clip" data-clip='{%s,"count":8}'></div>
                </div>
                <div class="p-content-detail">
                  <div class="p-content-detail__head">
                    <div class="p-content-detail__left">
                      <div class="c2-poster-l"><img src="%s" alt="%s"></div>
                      <div class="js-btn-mark" data-mark='{%s,"count":%d}'></div>
                      <div class="js-btn-clip" data-clip='{%s,"count":%d}'></div>
                    </div>
                    <div class="p-content-detail__main">
                      <h2 class="p-content-detail__title"><span>%s</span><small>2026年</small></h2>
                      <h3 class="p-content-detail__primary-info-title">%s</h3>
                      <h3 class="p-content-detail__primary-info-title">製作国・地域：</h3>
                      <div class="c2-rating-l__text">%s</div>
                    </div>
                  </div>
                </div>
                """.formatted(otherIds, otherIds, poster, title, ids, marks, ids, clips, title, dateInfo, score);
    }

    @Test
    void fetchSingleAnime_Released_ExtractsHeadInfoAndMarkPlusClip() {
        Mapping mapping = service.fetchAndSaveMapping("animes/3844/6185");

        assertEquals(Platform.Filmarks, mapping.getPlatformKey().getPlatform());
        assertEquals("animes/3844/6185", mapping.getPlatformKey().getPlatformId());
        assertEquals("葬送のフリーレン 第2期", mapping.getMappingInfo().getTitle().getTitleNative());
        assertEquals("https://example.com/frieren2.jpg", mapping.getMappingInfo().getCoverImage());
        assertEquals(LocalDate.of(2026, 1, 16), mapping.getMappingInfo().getStartDate());
        assertEquals(4.3, mapping.getRawScore());
        // 16704 + 10450 = 27154，不含其他作品的 7 + 8
        assertEquals(27154.0, mapping.getRawPopularity());
        // 评分人数取 Mark! 数，关注人数取 Mark! 与 Clip! 数之和
        assertEquals(16704L, mapping.getRatingCount());
        assertEquals(27154L, mapping.getMemberCount());
        assertNotNull(mapping.getNormalizedScore());
        assertNotNull(mapping.getNormalizedPopularity());
    }

    @Test
    void fetchSingleAnime_Unreleased_AllowsDashScoreAndMonthOnlyDate() {
        Mapping mapping = service.fetchAndSaveMapping("animes/5148/7040");

        assertEquals("ひらやすみ", mapping.getMappingInfo().getTitle().getTitleNative());
        assertEquals("https://example.com/hirayasumi.jpg", mapping.getMappingInfo().getCoverImage());
        assertNull(mapping.getMappingInfo().getStartDate());
        assertNull(mapping.getRawScore());
        assertEquals(352.0, mapping.getRawPopularity());
        assertNull(mapping.getNormalizedScore());
    }

    @Test
    void fetchSingleMovie_Released_ExtractsHeadInfoAndMarkPlusClip() {
        Mapping mapping = service.fetchAndSaveMapping("movies/114872");

        assertEquals("movies/114872", mapping.getPlatformKey().getPlatformId());
        assertEquals("ルックバック", mapping.getMappingInfo().getTitle().getTitleNative());
        assertEquals("https://example.com/lookback.jpg", mapping.getMappingInfo().getCoverImage());
        assertEquals(LocalDate.of(2024, 6, 28), mapping.getMappingInfo().getStartDate());
        assertEquals(4.1, mapping.getRawScore());
        // 193349 + 74542 = 267891
        assertEquals(267891.0, mapping.getRawPopularity());
    }

    @Test
    void fetchSingleMovie_Unreleased_ExtractsDateAndPopularityWithNullScore() {
        Mapping mapping = service.fetchAndSaveMapping("movies/132152");

        assertEquals("名探偵コナン ふたりの名探偵（シャーロック）", mapping.getMappingInfo().getTitle().getTitleNative());
        assertEquals(LocalDate.of(2027, 4, 16), mapping.getMappingInfo().getStartDate());
        assertNull(mapping.getRawScore());
        // 6 + 3106 = 3112
        assertEquals(3112.0, mapping.getRawPopularity());
    }

    @Test
    void fetchAndSaveMappings_SingleSeason_PaginatesAndSkipsIncompleteCards() {
        service.fetchAndSaveMappings(2025, Season.WINTER);

        ArgumentCaptor<Mapping> captor = ArgumentCaptor.forClass(Mapping.class);
        verify(mappingRepoService, times(2)).saveOrUpdate(captor.capture());

        List<Mapping> saved = captor.getAllValues();
        assertEquals("animes/3964/5997", saved.get(0).getPlatformKey().getPlatformId());
        // 评分不取短评的 5.0；热度 = 21819 + 8828
        assertEquals(4.1, saved.get(0).getRawScore());
        assertEquals(30647.0, saved.get(0).getRawPopularity());
        assertEquals(21819L, saved.get(0).getRatingCount());
        assertEquals(30647L, saved.get(0).getMemberCount());

        assertEquals("animes/4083/5525", saved.get(1).getPlatformKey().getPlatformId());
        assertEquals(4.2, saved.get(1).getRawScore());
        assertEquals(20546.0, saved.get(1).getRawPopularity());
    }

    @Test
    void fetchAndSaveMappings_NullSeason_FetchesYearList() {
        service.fetchAndSaveMappings(2025, null);

        ArgumentCaptor<Mapping> captor = ArgumentCaptor.forClass(Mapping.class);
        verify(mappingRepoService, times(4)).saveOrUpdate(captor.capture());

        List<String> ids = captor.getAllValues().stream()
                .map(m -> m.getPlatformKey().getPlatformId())
                .toList();
        assertEquals(List.of(
                "animes/3964/5997",
                "animes/1001/2001",
                "animes/1002/2002",
                "animes/1003/2003"
        ), ids);
    }

    @Test
    void search_InterleavesAnimeSeriesAndAnimeMovies() {
        List<FetchedMapping> results = service.search("薬屋のひとりごと");

        // 跳过无 ID 卡片和非アニメ类型的电影，动画和电影交替排列，多出的动画接在末尾
        assertEquals(List.of("animes/3964/5360", "movies/125549", "animes/3964/5997"),
                results.stream().map(FetchedMapping::platformId).toList());

        FetchedMapping series = results.get(0);
        assertEquals("薬屋のひとりごと 第1期", series.info().getTitle().getTitleNative());
        assertEquals(LocalDate.of(2023, 10, 21), series.info().getStartDate());
        assertEquals(4.2, series.rawScore());

        FetchedMapping movie = results.get(1);
        assertEquals("劇場版 薬屋のひとりごと 亡妃の秘宝", movie.info().getTitle().getTitleNative());
        // 电影卡片的日期标签为「上映日」
        assertEquals(LocalDate.of(2026, 12, 11), movie.info().getStartDate());
        assertNull(movie.rawScore());
        assertEquals(143.0, movie.rawPopularity());

        verify(mappingRepoService, never()).saveOrUpdate(any());
    }

    @Test
    void search_EncodesKeywordAsQueryValue() {
        assertTrue(service.search("A&B").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "3844/6185",
            "animes/3844/0",
            "movies/0",
            "animes/3844/1",
            "animes/3844/2"
    })
    void fetchAndSaveMapping_RejectsInvalidIdsAndMismatchedPages(String invalidId) {
        assertThrows(FetchFailedException.class, () -> service.fetchAndSaveMapping(invalidId));
        verify(mappingRepoService, never()).saveOrUpdate(any());
    }
}
