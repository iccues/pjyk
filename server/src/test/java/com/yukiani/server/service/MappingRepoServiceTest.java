package com.yukiani.server.service;

import com.yukiani.server.entity.Anime;
import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.MappingInfo;
import com.yukiani.server.entity.MappingMetricHistory;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.PlatformKey;
import com.yukiani.server.repo.AnimeRepository;
import com.yukiani.server.repo.MappingRepository;
import com.yukiani.server.repo.MappingMetricHistoryRepository;
import jakarta.annotation.Resource;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MappingRepoServiceTest {

    @Resource
    private MappingRepository mappingRepository;

    @Resource
    private AnimeRepository animeRepository;

    @Resource
    private MappingRepoService mappingRepoService;

    @Resource
    private MappingMetricHistoryRepository mappingMetricHistoryRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private MappingInfo testMappingInfo;

    @BeforeEach
    public void setUp() throws Exception {
        AnimeTitles testTitles = new AnimeTitles();
        testTitles.setTitleNative("Test Anime");
        testMappingInfo = new MappingInfo(testTitles, "https://example.com/image.jpg", null);
    }

    @AfterEach
    public void cleanup() {
        mappingMetricHistoryRepository.deleteAll();
        mappingRepository.deleteAll();
        animeRepository.deleteAll();
    }

    @Test
    public void testSaveOrUpdate_NewMapping_SavesDirectly() {
        Mapping newMapping = new Mapping();
        newMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        newMapping.setRawScore(8.5);
        newMapping.setNormalizedScore(85.0);
        newMapping.setMappingInfo(testMappingInfo);
        newMapping.setUpdateTime(Instant.now());

        Mapping result = mappingRepoService.saveOrUpdate(newMapping);

        Mapping saved = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(saved);
        // 返回的是持久化后的实例，带有生成的 mappingId
        assertSame(saved, result);
        assertNotNull(result.getMappingId());
        assertEquals(Platform.MyAnimeList, saved.getPlatformKey().getPlatform());
        assertEquals("12345", saved.getPlatformKey().getPlatformId());
        assertEquals(8.5, saved.getRawScore());
        assertEquals(85.0, saved.getNormalizedScore());
    }

    @Test
    public void testSaveOrUpdate_ExistingMapping_UpdatesFields() {
        AnimeTitles oldTitles = new AnimeTitles();
        oldTitles.setTitleNative("Old Anime");
        MappingInfo oldMappingInfo = new MappingInfo(oldTitles, "https://example.com/old.jpg", null);

        Mapping existingMapping = new Mapping();
        existingMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        existingMapping.setRawScore(8.0);
        existingMapping.setNormalizedScore(80.0);
        existingMapping.setMappingInfo(oldMappingInfo);
        existingMapping.setUpdateTime(Instant.parse("2024-01-01T00:00:00Z"));
        existingMapping = mappingRepository.save(existingMapping);

        Long originalId = existingMapping.getMappingId();
        Integer originalVersion = existingMapping.getVersion();

        Mapping updateMapping = new Mapping();
        updateMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        updateMapping.setRawScore(8.5);
        updateMapping.setNormalizedScore(85.0);
        updateMapping.setMappingInfo(testMappingInfo);
        Instant newUpdateTime = Instant.now();
        updateMapping.setUpdateTime(newUpdateTime);

        Mapping result = mappingRepoService.saveOrUpdate(updateMapping);

        Mapping updated = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(updated);
        // 返回的是数据库中已有的那一行，而不是传入的 updateMapping
        assertSame(updated, result);
        assertEquals(originalId, updated.getMappingId());
        assertEquals(8.5, updated.getRawScore());
        assertEquals(85.0, updated.getNormalizedScore());
        assertEquals(testMappingInfo, updated.getMappingInfo());
        assertEquals(newUpdateTime, updated.getUpdateTime());
        assertEquals(originalVersion + 1, updated.getVersion());
    }

    @Test
    public void testSaveOrUpdate_ExistingMapping_PreservesAnimeRelationship() {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative("Test Anime");
        Anime anime = new Anime();
        anime.setTitle(titles);
        anime = animeRepository.save(anime);

        Mapping existingMapping = new Mapping();
        existingMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        existingMapping.setRawScore(8.0);
        existingMapping.setAnime(anime);
        existingMapping.setUpdateTime(Instant.now());
        mappingRepository.save(existingMapping);

        Mapping updateMapping = new Mapping();
        updateMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        updateMapping.setRawScore(8.5);
        updateMapping.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(updateMapping);

        Mapping updated = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(updated);
        assertNotNull(updated.getAnime());
        assertEquals(anime.getAnimeId(), updated.getAnime().getAnimeId());
        assertEquals(8.5, updated.getRawScore());
    }

    @Test
    public void testSaveOrUpdate_DifferentPlatformsWithSameId() {
        Mapping malMapping = new Mapping();
        malMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        malMapping.setRawScore(8.5);
        malMapping.setUpdateTime(Instant.now());

        Mapping bangumiMapping = new Mapping();
        bangumiMapping.setPlatformKey(new PlatformKey(Platform.Bangumi, "12345"));
        bangumiMapping.setRawScore(7.8);
        bangumiMapping.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(malMapping);
        mappingRepoService.saveOrUpdate(bangumiMapping);

        Mapping savedMal = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        Mapping savedBangumi = mappingRepository.findByPlatformKey(new PlatformKey(Platform.Bangumi, "12345"));

        assertNotNull(savedMal);
        assertNotNull(savedBangumi);
        assertNotEquals(savedMal.getMappingId(), savedBangumi.getMappingId());
    }

    @Test
    public void testSaveOrUpdate_UpdateScoreToNull() {
        Mapping existingMapping = new Mapping();
        existingMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        existingMapping.setRawScore(8.5);
        existingMapping.setNormalizedScore(85.0);
        existingMapping.setUpdateTime(Instant.now());
        mappingRepository.save(existingMapping);

        Mapping updateMapping = new Mapping();
        updateMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        updateMapping.setRawScore(null);
        updateMapping.setNormalizedScore(null);
        updateMapping.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(updateMapping);

        Mapping updated = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(updated);
        assertNull(updated.getRawScore());
        assertNull(updated.getNormalizedScore());
    }

    @Test
    public void testSaveOrUpdate_UpdateMappingInfoToNull() {
        Mapping existingMapping = new Mapping();
        existingMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        existingMapping.setMappingInfo(testMappingInfo);
        existingMapping.setUpdateTime(Instant.now());
        mappingRepository.save(existingMapping);

        Mapping updateMapping = new Mapping();
        updateMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        updateMapping.setMappingInfo(null);
        updateMapping.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(updateMapping);

        Mapping updated = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(updated);
        assertNull(updated.getMappingInfo());
    }

    @Test
    public void testSaveOrUpdate_SamePlatformDifferentIds() {
        Mapping mapping1 = new Mapping();
        mapping1.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        mapping1.setRawScore(8.5);
        mapping1.setUpdateTime(Instant.now());

        Mapping mapping2 = new Mapping();
        mapping2.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "67890"));
        mapping2.setRawScore(7.8);
        mapping2.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(mapping1);
        mappingRepoService.saveOrUpdate(mapping2);

        Mapping saved1 = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        Mapping saved2 = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "67890"));

        assertNotNull(saved1);
        assertNotNull(saved2);
        assertNotEquals(saved1.getMappingId(), saved2.getMappingId());
        assertEquals(8.5, saved1.getRawScore());
        assertEquals(7.8, saved2.getRawScore());
    }

    @Test
    public void testSaveOrUpdate_MultipleUpdatesToSameMapping() {
        Mapping initialMapping = new Mapping();
        initialMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        initialMapping.setRawScore(8.0);
        initialMapping.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(initialMapping);

        Mapping update1 = new Mapping();
        update1.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        update1.setRawScore(8.5);
        update1.setUpdateTime(Instant.parse("2024-01-01T00:00:00Z"));

        mappingRepoService.saveOrUpdate(update1);

        Mapping update2 = new Mapping();
        update2.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        update2.setRawScore(9.0);
        update2.setUpdateTime(Instant.parse("2024-01-02T00:00:00Z"));

        mappingRepoService.saveOrUpdate(update2);

        Mapping finalMapping = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(finalMapping);
        assertEquals(9.0, finalMapping.getRawScore());
        assertEquals(Instant.parse("2024-01-02T00:00:00Z"), finalMapping.getUpdateTime());
        assertEquals(2, finalMapping.getVersion());
    }

    @Test
    public void testSaveOrUpdate_WithZeroScores() {
        Mapping newMapping = new Mapping();
        newMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        newMapping.setRawScore(0.0);
        newMapping.setNormalizedScore(0.0);
        newMapping.setUpdateTime(Instant.now());

        mappingRepoService.saveOrUpdate(newMapping);

        Mapping saved = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertNotNull(saved);
        assertEquals(0.0, saved.getRawScore());
        assertEquals(0.0, saved.getNormalizedScore());
    }

    @Test
    public void testSaveOrUpdate_NaturalIdUniqueness() {
        Mapping mapping1 = new Mapping();
        mapping1.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        mapping1.setRawScore(8.5);
        mapping1.setUpdateTime(Instant.now());
        mappingRepoService.saveOrUpdate(mapping1);

        Mapping mapping2 = new Mapping();
        mapping2.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        mapping2.setRawScore(9.0);
        mapping2.setUpdateTime(Instant.now());
        mappingRepoService.saveOrUpdate(mapping2);

        long count = mappingRepository.count();
        assertEquals(1, count);

        Mapping saved = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertEquals(9.0, saved.getRawScore());
    }

    @Test
    public void testSaveOrUpdate_OptimisticLockingVersion() {
        Mapping initialMapping = new Mapping();
        initialMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        initialMapping.setRawScore(8.0);
        initialMapping.setUpdateTime(Instant.now());
        mappingRepoService.saveOrUpdate(initialMapping);

        Mapping saved = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertEquals(0, saved.getVersion());

        Mapping updateMapping = new Mapping();
        updateMapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        updateMapping.setRawScore(8.5);
        updateMapping.setUpdateTime(Instant.now());
        mappingRepoService.saveOrUpdate(updateMapping);

        Mapping updated = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertEquals(1, updated.getVersion());
    }
    private List<MappingMetricHistory> historyByTime() {
        return mappingMetricHistoryRepository.findAll().stream()
                .sorted(Comparator.comparing(MappingMetricHistory::getRecordedAt))
                .toList();
    }

    private Mapping metricMapping(Double rawScore, Double rawPopularity, Instant updateTime) {
        Mapping mapping = new Mapping();
        mapping.setPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        mapping.setRawScore(rawScore);
        mapping.setRawPopularity(rawPopularity);
        mapping.setMappingInfo(testMappingInfo);
        mapping.setUpdateTime(updateTime);
        return mapping;
    }

    @Test
    public void testSaveOrUpdate_NewMapping_RecordsFirstSnapshot() {
        Instant recordedAt = Instant.parse("2024-01-01T00:00:00Z");

        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, recordedAt));

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(1, history.size());
        MappingMetricHistory snapshot = history.get(0);
        assertEquals(Platform.MyAnimeList, snapshot.getPlatformKey().getPlatform());
        assertEquals("12345", snapshot.getPlatformKey().getPlatformId());
        assertEquals(8.5, snapshot.getRawScore());
        assertEquals(1000.0, snapshot.getRawPopularity());
        assertEquals(recordedAt, snapshot.getRecordedAt());
    }

    @Test
    public void testSaveOrUpdate_NewMappingWithoutMetrics_RecordsSnapshot() {
        mappingRepoService.saveOrUpdate(metricMapping(null, null, Instant.parse("2024-01-01T00:00:00Z")));

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(1, history.size());
        assertNull(history.get(0).getRawScore());
        assertNull(history.get(0).getRawPopularity());

        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-02T00:00:00Z")));

        assertEquals(2, mappingMetricHistoryRepository.count());
    }

    @Test
    public void testSaveOrUpdate_UnchangedMetrics_StillRecordsSnapshot() {
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-01T00:00:00Z")));
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-02T00:00:00Z")));

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(2, history.size());
        assertEquals(Instant.parse("2024-01-02T00:00:00Z"), history.get(1).getRecordedAt());
    }

    @Test
    public void testSaveOrUpdate_ScoreChanged_RecordsSnapshot() {
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-01T00:00:00Z")));
        mappingRepoService.saveOrUpdate(metricMapping(8.6, 1000.0, Instant.parse("2024-01-02T00:00:00Z")));

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(2, history.size());
        assertEquals(8.6, history.get(1).getRawScore());
        assertEquals(Instant.parse("2024-01-02T00:00:00Z"), history.get(1).getRecordedAt());
    }

    @Test
    public void testSaveOrUpdate_PopularityChanged_RecordsSnapshot() {
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-01T00:00:00Z")));
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1200.0, Instant.parse("2024-01-02T00:00:00Z")));

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(2, history.size());
        assertEquals(8.5, history.get(1).getRawScore());
        assertEquals(1200.0, history.get(1).getRawPopularity());
    }

    @Test
    public void testSaveOrUpdate_MetricsClearedToNull_RecordsSnapshot() {
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-01T00:00:00Z")));
        mappingRepoService.saveOrUpdate(metricMapping(null, null, Instant.parse("2024-01-02T00:00:00Z")));

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(2, history.size());
        assertNull(history.get(1).getRawScore());
        assertNull(history.get(1).getRawPopularity());
    }

    @Test
    public void testSaveOrUpdate_CopiesRatingAndMemberCount() {
        Mapping first = metricMapping(8.5, 1000.0, Instant.parse("2024-01-01T00:00:00Z"));
        first.setRatingCount(1000L);
        first.setMemberCount(3000L);
        mappingRepoService.saveOrUpdate(first);

        Mapping second = metricMapping(8.5, 1200.0, Instant.parse("2024-01-02T00:00:00Z"));
        second.setRatingCount(1200L);
        second.setMemberCount(3500L);
        mappingRepoService.saveOrUpdate(second);

        Mapping updated = mappingRepository.findByPlatformKey(new PlatformKey(Platform.MyAnimeList, "12345"));
        assertEquals(1200L, updated.getRatingCount());
        assertEquals(3500L, updated.getMemberCount());

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(2, history.size());
        assertEquals(1000L, history.get(0).getRatingCount());
        assertEquals(3000L, history.get(0).getMemberCount());
        assertEquals(1200L, history.get(1).getRatingCount());
        assertEquals(3500L, history.get(1).getMemberCount());
    }

    @Test
    public void testMetricHistory_SurvivesMappingDeletion() {
        mappingRepoService.saveOrUpdate(metricMapping(8.5, 1000.0, Instant.parse("2024-01-01T00:00:00Z")));
        mappingRepository.flush();
        entityManager.clear();

        PlatformKey key = new PlatformKey(Platform.MyAnimeList, "12345");
        Mapping saved = mappingRepository.findByPlatformKey(key);
        assertNotNull(saved);
        assertEquals(key, saved.getPlatformKey());
        mappingRepository.delete(saved);
        mappingRepository.flush();
        entityManager.clear();

        List<MappingMetricHistory> history = historyByTime();
        assertEquals(1, history.size());
        assertEquals(key, history.get(0).getPlatformKey());
    }
}
