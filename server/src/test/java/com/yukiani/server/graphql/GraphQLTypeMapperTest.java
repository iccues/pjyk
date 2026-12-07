package com.yukiani.server.graphql;

import com.yukiani.server.generated.types.AnimePage;
import com.yukiani.server.generated.types.AnimeMetricPoint;
import com.yukiani.server.generated.types.MappingMetricPoint;
import com.yukiani.server.service.MetricTimelineService;
import com.yukiani.server.generated.types.PageInfo;
import com.yukiani.server.entity.Anime;
import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.PlatformKey;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class GraphQLTypeMapperTest {

    @Resource
    private GraphQLTypeMapper graphQLTypeMapper;

    private Anime testAnime;

    @BeforeEach
    public void setUp() {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative("進撃の巨人");
        titles.setTitleRomaji("Shingeki no Kyojin");
        titles.setTitleEn("Attack on Titan");
        titles.setTitleCn("进击的巨人");

        testAnime = new Anime();
        testAnime.setAnimeId(42L);
        testAnime.setTitle(titles);
        testAnime.setCoverImage("https://example.com/cover.jpg");
        testAnime.setStartDate(LocalDate.of(2024, 4, 1));
        testAnime.setAverageScore(9.2);
        testAnime.setPopularity(98765.0);

        Mapping mapping = new Mapping();
        mapping.setMappingId(10L);
        mapping.setPlatformKey(new PlatformKey(Platform.AniList, "16498"));
        mapping.setRawScore(88.0);
        mapping.setNormalizedScore(8.8);
        mapping.setRawPopularity(50000.0);
        mapping.setNormalizedPopularity(0.9);
        mapping.setRatingCount(20000L);
        mapping.setMemberCount(50000L);
        mapping.setAnime(testAnime);

        testAnime.setMappings(List.of(mapping));
    }

    // ============ toSortBy 测试 ============

    @Test
    public void testToSortBy_SCORE() {
        com.yukiani.server.entity.SortBy result =
                graphQLTypeMapper.toSortBy(com.yukiani.server.generated.types.SortBy.SCORE);
        assertEquals(com.yukiani.server.entity.SortBy.SCORE, result);
    }

    @Test
    public void testToSortBy_POPULARITY() {
        com.yukiani.server.entity.SortBy result =
                graphQLTypeMapper.toSortBy(com.yukiani.server.generated.types.SortBy.POPULARITY);
        assertEquals(com.yukiani.server.entity.SortBy.POPULARITY, result);
    }

    @Test
    public void testToSortBy_Null() {
        com.yukiani.server.entity.SortBy result = graphQLTypeMapper.toSortBy(null);
        assertNull(result);
    }

    // ============ toSeason 测试 ============

    @Test
    public void testToSeason_WINTER() {
        com.yukiani.server.entity.Season result =
                graphQLTypeMapper.toSeason(com.yukiani.server.generated.types.Season.WINTER);
        assertEquals(com.yukiani.server.entity.Season.WINTER, result);
    }

    @Test
    public void testToSeason_SPRING() {
        com.yukiani.server.entity.Season result =
                graphQLTypeMapper.toSeason(com.yukiani.server.generated.types.Season.SPRING);
        assertEquals(com.yukiani.server.entity.Season.SPRING, result);
    }

    @Test
    public void testToSeason_SUMMER() {
        com.yukiani.server.entity.Season result =
                graphQLTypeMapper.toSeason(com.yukiani.server.generated.types.Season.SUMMER);
        assertEquals(com.yukiani.server.entity.Season.SUMMER, result);
    }

    @Test
    public void testToSeason_FALL() {
        com.yukiani.server.entity.Season result =
                graphQLTypeMapper.toSeason(com.yukiani.server.generated.types.Season.FALL);
        assertEquals(com.yukiani.server.entity.Season.FALL, result);
    }

    @Test
    public void testToSeason_Null() {
        com.yukiani.server.entity.Season result = graphQLTypeMapper.toSeason(null);
        assertNull(result);
    }

    // ============ longToString 测试 ============

    @Test
    public void testLongToString_ValidId() {
        String result = graphQLTypeMapper.longToString(42L);
        assertEquals("42", result);
    }

    @Test
    public void testLongToString_Zero() {
        String result = graphQLTypeMapper.longToString(0L);
        assertEquals("0", result);
    }

    @Test
    public void testLongToString_Null() {
        String result = graphQLTypeMapper.longToString(null);
        assertNull(result);
    }

    // ============ localDateToString 测试 ============

    @Test
    public void testLocalDateToString_ValidDate() {
        String result = graphQLTypeMapper.localDateToString(LocalDate.of(2024, 4, 1));
        assertEquals("2024-04-01", result);
    }

    @Test
    public void testLocalDateToString_Null() {
        String result = graphQLTypeMapper.localDateToString(null);
        assertNull(result);
    }

    // ============ toGraphQLAnime 测试 ============

    @Test
    public void testToGraphQLAnime_AllFields() {
        com.yukiani.server.generated.types.Anime result = graphQLTypeMapper.toGraphQLAnime(testAnime);

        assertNotNull(result);
        // animeId: Long -> String
        assertEquals("42", result.getAnimeId());
        // 标题映射
        assertNotNull(result.getTitle());
        assertEquals("進撃の巨人", result.getTitle().getTitleNative());
        assertEquals("Shingeki no Kyojin", result.getTitle().getTitleRomaji());
        assertEquals("Attack on Titan", result.getTitle().getTitleEn());
        assertEquals("进击的巨人", result.getTitle().getTitleCn());
        // coverImage
        assertEquals("https://example.com/cover.jpg", result.getCoverImage());
        // startDate: LocalDate -> String
        assertEquals("2024-04-01", result.getStartDate());
        // 数值字段
        assertEquals(9.2, result.getAverageScore());
        assertEquals(98765.0, result.getPopularity());
        // mappings
        assertNotNull(result.getMappings());
        assertEquals(1, result.getMappings().size());
    }

    @Test
    public void testToGraphQLAnime_NullStartDate() {
        testAnime.setStartDate(null);

        com.yukiani.server.generated.types.Anime result = graphQLTypeMapper.toGraphQLAnime(testAnime);

        assertNotNull(result);
        assertNull(result.getStartDate());
    }

    @Test
    public void testToGraphQLAnime_EmptyMappings() {
        testAnime.setMappings(new ArrayList<>());

        com.yukiani.server.generated.types.Anime result = graphQLTypeMapper.toGraphQLAnime(testAnime);

        assertNotNull(result);
        assertNotNull(result.getMappings());
        assertEquals(0, result.getMappings().size());
    }

    @Test
    public void testToGraphQLAnime_SortedMappings() {
        Mapping filmarks = createMapping(101L, Platform.Filmarks, "fm-1");
        Mapping anilist = createMapping(102L, Platform.AniList, "al-1");
        Mapping mal = createMapping(103L, Platform.MyAnimeList, "mal-1");
        Mapping bangumiHighId = createMapping(205L, Platform.Bangumi, "bgm-2");
        Mapping bangumiLowId = createMapping(104L, Platform.Bangumi, "bgm-1");

        testAnime.setMappings(List.of(filmarks, anilist, bangumiHighId, mal, bangumiLowId));

        com.yukiani.server.generated.types.Anime result = graphQLTypeMapper.toGraphQLAnime(testAnime);

        assertNotNull(result);
        assertEquals(
                List.of("104", "205", "103", "102", "101"),
                result.getMappings().stream()
                        .map(com.yukiani.server.generated.types.Mapping::getMappingId)
                        .toList()
        );
    }

    private static Mapping createMapping(Long mappingId, Platform platform, String platformId) {
        Mapping mapping = new Mapping();
        mapping.setMappingId(mappingId);
        mapping.setPlatformKey(new PlatformKey(platform, platformId));
        return mapping;
    }

    // ============ toGraphQLMapping 测试 ============

    @Test
    public void testToGraphQLMapping_AllFields() {
        Mapping mapping = testAnime.getMappings().get(0);

        com.yukiani.server.generated.types.Mapping result = graphQLTypeMapper.toGraphQLMapping(mapping);

        assertNotNull(result);
        // mappingId: Long -> String
        assertEquals("10", result.getMappingId());
        assertEquals(com.yukiani.server.generated.types.Platform.AniList, result.getPlatformKey().getPlatform());
        assertEquals("16498", result.getPlatformKey().getPlatformId());
        assertEquals(88.0, result.getRawScore());
        assertEquals(8.8, result.getNormalizedScore());
        assertEquals(50000.0, result.getRawPopularity());
        assertEquals(0.9, result.getNormalizedPopularity());
        assertEquals(20000, result.getRatingCount());
        assertEquals(50000, result.getMemberCount());
    }

    @Test
    public void testToGraphQLMapping_NullScores() {
        Mapping mapping = new Mapping();
        mapping.setMappingId(20L);
        mapping.setPlatformKey(new PlatformKey(Platform.Bangumi, "99999"));
        // rawScore / normalizedScore 均为 null

        com.yukiani.server.generated.types.Mapping result = graphQLTypeMapper.toGraphQLMapping(mapping);

        assertNotNull(result);
        assertEquals("20", result.getMappingId());
        assertNull(result.getRawScore());
        assertNull(result.getNormalizedScore());
        assertNull(result.getRawPopularity());
        assertNull(result.getNormalizedPopularity());
        assertNull(result.getRatingCount());
        assertNull(result.getMemberCount());
    }

    // ============ toAnimePage 测试 ============

    @Test
    public void testToAnimePage_SinglePage() {
        List<Anime> animeList = List.of(testAnime);
        PageRequest pageRequest = PageRequest.of(0, 30);
        Page<Anime> page = new PageImpl<>(animeList, pageRequest, 1);

        AnimePage result = graphQLTypeMapper.toAnimePage(page);

        assertNotNull(result);
        // content
        assertNotNull(result.getContent());
        assertEquals(1, result.getContent().size());
        assertEquals("42", result.getContent().get(0).getAnimeId());
        // pageInfo
        PageInfo pageInfo = result.getPageInfo();
        assertNotNull(pageInfo);
        assertEquals(30, pageInfo.getSize());
        assertEquals(0, pageInfo.getNumber());
        assertEquals(1, pageInfo.getTotalElements());
        assertEquals(1, pageInfo.getTotalPages());
    }

    @Test
    public void testToAnimePage_EmptyPage() {
        PageRequest pageRequest = PageRequest.of(0, 30);
        Page<Anime> emptyPage = new PageImpl<>(List.of(), pageRequest, 0);

        AnimePage result = graphQLTypeMapper.toAnimePage(emptyPage);

        assertNotNull(result);
        assertNotNull(result.getContent());
        assertEquals(0, result.getContent().size());

        PageInfo pageInfo = result.getPageInfo();
        assertNotNull(pageInfo);
        assertEquals(0, pageInfo.getTotalElements());
        assertEquals(0, pageInfo.getTotalPages());
    }

    @Test
    public void testToAnimePage_MultiPage() {
        // 模拟总共 100 条数据，每页 10 条，当前第 2 页（0-indexed）
        List<Anime> animeList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Anime anime = new Anime();
            anime.setAnimeId((long) (i + 10));
            AnimeTitles t = new AnimeTitles();
            t.setTitleNative("动画" + i);
            anime.setTitle(t);
            anime.setMappings(new ArrayList<>());
            animeList.add(anime);
        }
        PageRequest pageRequest = PageRequest.of(2, 10);
        Page<Anime> page = new PageImpl<>(animeList, pageRequest, 100);

        AnimePage result = graphQLTypeMapper.toAnimePage(page);

        assertNotNull(result);
        assertEquals(10, result.getContent().size());

        PageInfo pageInfo = result.getPageInfo();
        assertEquals(10, pageInfo.getSize());
        assertEquals(2, pageInfo.getNumber());
        assertEquals(100, pageInfo.getTotalElements());
        assertEquals(10, pageInfo.getTotalPages());
    }
    @Test
    public void testToPlatformKey() {
        for (var platform : com.yukiani.server.generated.types.Platform.values()) {
            var key = new com.yukiani.server.generated.types.PlatformKey(platform, "123");
            assertEquals(new PlatformKey(Platform.valueOf(platform.name()), "123"),
                    graphQLTypeMapper.toPlatformKey(key));
        }
        assertNull(graphQLTypeMapper.toPlatformKey(null));
    }

    // ============ 指标历史点转换测试 ============

    @Test
    public void testToGraphQLAnimeMetricPoint() {
        MetricTimelineService.AnimePoint point = new MetricTimelineService.AnimePoint(
                LocalDate.of(2026, 9, 14), 75.5, 30000.0);

        AnimeMetricPoint result = graphQLTypeMapper.toGraphQLAnimeMetricPoint(point);

        assertNotNull(result);
        assertEquals("2026-09-14", result.getDate());
        assertEquals(75.5, result.getAverageScore());
        assertEquals(30000.0, result.getPopularity());
        assertNull(graphQLTypeMapper.toGraphQLAnimeMetricPoint(null));
    }

    @Test
    public void testToGraphQLMappingMetricPoint() {
        MetricTimelineService.MappingPoint point = new MetricTimelineService.MappingPoint(
                LocalDate.of(2026, 9, 14), 8.0, 66.6, 25000.0, 10000.0);

        MappingMetricPoint result = graphQLTypeMapper.toGraphQLMappingMetricPoint(point);

        assertNotNull(result);
        assertEquals("2026-09-14", result.getDate());
        assertEquals(8.0, result.getRawScore());
        assertEquals(66.6, result.getNormalizedScore());
        assertEquals(25000.0, result.getRawPopularity());
        assertEquals(10000.0, result.getNormalizedPopularity());
        assertNull(graphQLTypeMapper.toGraphQLMappingMetricPoint(null));
    }
}
