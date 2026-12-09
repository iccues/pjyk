package com.yukiani.server.service.fetch;

import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.MappingInfo;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.Season;
import com.yukiani.server.util.RetryUtil;
import jakarta.annotation.Resource;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通过 Filmarks 网页抓取动画 Mapping：评分为五分制，评分人数为 Mark! 数，关注人数为 Mark! 与 Clip! 数之和。
 *
 * <p>platformId 为 {@code animes/{seriesId}/{seasonId}} 或 {@code movies/{movieId}}。</p>
 */
@Service
public class FilmarksFetchService extends AbstractAnimeFetchService {

    private static final Pattern PLATFORM_ID_PATTERN =
            Pattern.compile("^(animes/[1-9][0-9]*/[1-9][0-9]*|movies/[1-9][0-9]*)$");
    private static final Pattern DATE_PATTERN = Pattern.compile("([0-9]{4})年([0-9]{2})月([0-9]{2})日");

    /** 带「アニメ」类型的电影卡片。 */
    private static final String ANIME_MOVIE_CARD = ".js-cassette:has(a[href=\"/list/genre/61\"])";

    /** 连续请求之间的等待时间。 */
    Duration requestInterval = Duration.ofMillis(2500);

    @Resource
    WebClient filmarksWebClient;

    @Resource
    ObjectMapper objectMapper;

    @Override
    protected Platform getPlatform() {
        return Platform.Filmarks;
    }

    @Override
    protected List<FetchedMapping> fetchMappings(int year, Season season) {
        // season 为空时请求全年列表
        String path = "/list-anime/release_year/" + year + (season == null ? "" : "/" + season.toMonth());
        List<FetchedMapping> list = new ArrayList<>();
        for (int page = 1; ; page++) {
            Document doc = fetchDocument(page == 1 ? path : path + "?page=" + page);
            if (doc == null) {
                break;
            }
            Elements cards = doc.select(".js-cassette");
            list.addAll(parseCards(cards));
            if (cards.isEmpty() || doc.selectFirst("a[rel=next]") == null) {
                break;
            }
            waitInterval();
        }
        return list;
    }

    @Override
    protected List<FetchedMapping> searchMappings(String keyword) {
        Document animeDocument = fetchDocument("/search/animes?q={keyword}", keyword);
        List<FetchedMapping> animes = animeDocument == null
                ? List.of()
                : parseCards(animeDocument.select(".js-cassette"));
        waitInterval();
        // 电影搜索结果包含真人电影，只保留动画
        Document movieDocument = fetchDocument("/search/movies?q={keyword}", keyword);
        List<FetchedMapping> movies = movieDocument == null
                ? List.of()
                : parseCards(movieDocument.select(ANIME_MOVIE_CARD));
        return interleave(animes, movies);
    }

    /** 交替合并两个列表，较长列表的剩余部分接在末尾。 */
    private static <T> List<T> interleave(List<T> first, List<T> second) {
        List<T> merged = new ArrayList<>(first.size() + second.size());
        for (int i = 0; i < Math.max(first.size(), second.size()); i++) {
            if (i < first.size()) {
                merged.add(first.get(i));
            }
            if (i < second.size()) {
                merged.add(second.get(i));
            }
        }
        return merged;
    }

    /** 解析作品卡片，跳过无法识别作品的卡片。 */
    private List<FetchedMapping> parseCards(Elements cards) {
        return cards.stream()
                .map(this::parseListCard)
                .filter(Objects::nonNull)
                .toList();
    }

    private FetchedMapping parseListCard(Element card) {
        JsonNode mark = parseJson(card.attr("data-mark"));
        String platformId = platformIdOf(mark);
        if (platformId == null) {
            return null;
        }
        JsonNode clip = parseJson(card.attr("data-clip"));
        // 列表封面是缩略图（300×420），单条同步时会换成详情页封面（520×728）
        MappingInfo info = createInfo(
                card.select(".p-content-cassette__title").text(),
                card.select(".p-content-cassette__jacket img").attr("src"),
                parseDate(card.select(".p-content-cassette__other-info-title:matches(^(公開日|上映日)：) + span").text())
        );
        // 卡片评分区的评分，不含下方短评
        Double rawScore = parseScore(card.select(".p-content-cassette__rate .c-rating__score").text());
        return toFetchedMapping(platformId, info, rawScore, mark, clip);
    }

    @Override
    protected FetchedMapping fetchSingleMapping(String platformId) {
        if (platformId == null || !PLATFORM_ID_PATTERN.matcher(platformId).matches()) {
            throw new IllegalArgumentException(
                    "Filmarks platformId 格式应为 animes/{seriesId}/{seasonId} 或 movies/{movieId}: " + platformId);
        }
        Document doc = fetchDocument("/" + platformId);
        // 从详情页头部区域读取标题、封面、日期、评分和 Mark!/Clip! 计数
        Element head = doc == null ? null : doc.selectFirst(".p-content-detail__head");
        if (head == null) {
            return null;
        }
        JsonNode mark = parseJson(head.select(".js-btn-mark").attr("data-mark"));
        JsonNode clip = parseJson(head.select(".js-btn-clip").attr("data-clip"));
        MappingInfo info = createInfo(
                head.select(".p-content-detail__title > span").text(),
                head.select(".c2-poster-l img").attr("src"),
                parseDate(head.select(".p-content-detail__primary-info-title:matches(^(公開日|上映日)：)").text())
        );
        Double rawScore = parseScore(head.select(".c2-rating-l__text").text());
        return toFetchedMapping(platformIdOf(mark), info, rawScore, mark, clip);
    }

    /** 评分人数取 Mark! 数，关注人数取 Mark! 与 Clip! 数之和；两者都缺失时关注人数为 {@code null}。 */
    private static FetchedMapping toFetchedMapping(String platformId, MappingInfo info, Double rawScore,
                                                   JsonNode mark, JsonNode clip) {
        Long markCount = count(mark);
        Long clipCount = count(clip);
        Long memberCount = markCount == null && clipCount == null
                ? null
                : (markCount == null ? 0 : markCount) + (clipCount == null ? 0 : clipCount);
        return new FetchedMapping(platformId, info, rawScore, markCount, memberCount);
    }

    /**
     * 请求页面并解析。
     *
     * @return 页面文档；响应体为空时返回 {@code null}
     */
    private Document fetchDocument(String uriTemplate, Object... uriVariables) {
        String html = RetryUtil.executeWithRetry(
                () -> filmarksWebClient.get()
                        .uri(uriTemplate, uriVariables)
                        .accept(MediaType.TEXT_HTML)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block(),
                "Filmarks.fetchDocument(uri=" + uriTemplate + ", variables=" + Arrays.toString(uriVariables) + ")"
        );
        return html == null ? null : Jsoup.parse(html);
    }

    /** 等待一个请求间隔。 */
    private void waitInterval() {
        try {
            Thread.sleep(requestInterval);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Filmarks 请求等待被中断", e);
        }
    }

    /** 解析 JSON 字符串；为空时返回 missing node。 */
    private JsonNode parseJson(String json) {
        if (json == null || json.isBlank()) {
            return objectMapper.missingNode();
        }
        return objectMapper.readTree(json);
    }

    /** 按 Mark!/Clip! 数据中的作品 ID 拼出 platformId；没有有效 ID 时返回 {@code null}。 */
    private static String platformIdOf(JsonNode data) {
        long movieId = data.path("movie_id").asLong(-1);
        if (movieId > 0) {
            return "movies/" + movieId;
        }
        long seriesId = data.path("anime_series_id").asLong(-1);
        long seasonId = data.path("anime_season_id").asLong(-1);
        return seriesId > 0 && seasonId > 0 ? "animes/" + seriesId + "/" + seasonId : null;
    }

    /** 读取 Mark!/Clip! 数据中的计数；缺失或不是数字时返回 {@code null}。 */
    private static Long count(JsonNode data) {
        JsonNode count = data.path("count");
        return count.isNumber() ? Math.max(0, count.asLong()) : null;
    }

    /** 构造 MappingInfo，空白的标题和封面记为 {@code null}。 */
    private static MappingInfo createInfo(String title, String coverImage, LocalDate startDate) {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative(title.isBlank() ? null : title.strip());
        return new MappingInfo(titles, coverImage.isBlank() ? null : coverImage, startDate);
    }

    /** 解析五分制评分；无法解析（如 {@code -}）或非正数时返回 {@code null}。 */
    private static Double parseScore(String text) {
        try {
            double score = Double.parseDouble(text);
            return score > 0 ? score : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 取文本中第一个 {@code yyyy年MM月dd日}；只有年月或日期无效时返回 {@code null}。 */
    private static LocalDate parseDate(String text) {
        Matcher matcher = DATE_PATTERN.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        try {
            return LocalDate.of(
                    Integer.parseInt(matcher.group(1)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3))
            );
        } catch (DateTimeException e) {
            return null;
        }
    }
}
