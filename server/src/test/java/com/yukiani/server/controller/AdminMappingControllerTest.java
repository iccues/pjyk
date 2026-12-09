package com.yukiani.server.controller;

import com.yukiani.server.dto.admin.UpdateMappingAnimeRequest;
import com.yukiani.server.entity.Anime;
import com.yukiani.server.entity.AnimeTitles;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.MappingInfo;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.PlatformKey;
import com.yukiani.server.entity.ReviewStatus;
import com.yukiani.server.repo.AnimeRepository;
import com.yukiani.server.repo.MappingRepository;
import com.yukiani.server.service.fetch.AbstractAnimeFetchService;
import com.yukiani.server.service.fetch.AbstractAnimeFetchService.FetchedMapping;
import com.yukiani.server.service.fetch.FetchService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AdminMappingControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private AnimeRepository animeRepository;

    @Resource
    private MappingRepository mappingRepository;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private FetchService fetchService;

    @AfterEach
    public void cleanup() {
        mappingRepository.deleteAll();
        animeRepository.deleteAll();
    }

    @Test
    public void testGetUnmappedMappingList() throws Exception {
        // 准备测试数据 - 未关联的 mapping
        Mapping unmappedMapping1 = createMapping(Platform.MyAnimeList, "12345");
        Mapping unmappedMapping2 = createMapping(Platform.Bangumi, "67890");
        mappingRepository.save(unmappedMapping1);
        mappingRepository.save(unmappedMapping2);

        // 准备测试数据 - 已关联的 mapping
        Anime anime = createAnime("测试动画");
        anime = animeRepository.save(anime);
        Mapping mappedMapping = createMapping(Platform.AniList, "11111");
        mappedMapping.setAnime(anime);
        mappingRepository.save(mappedMapping);

        mockMvc.perform(get("/api/admin/mappings/unlinked"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[*].platformKey.platform", containsInAnyOrder("MyAnimeList", "Bangumi")));
    }

    @Test
    public void testGetUnmappedMappingList_EmptyResult() throws Exception {
        mockMvc.perform(get("/api/admin/mappings/unlinked"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    public void testUpdateMappingAnime_LinkMappingToAnime() throws Exception {
        // 准备未关联的 mapping
        Mapping mapping = createMapping(Platform.MyAnimeList, "12345");
        mapping = mappingRepository.save(mapping);

        // 准备动画
        Anime anime = createAnime("目标动画");
        anime = animeRepository.save(anime);

        UpdateMappingAnimeRequest request = new UpdateMappingAnimeRequest(
                mapping.getMappingId(),
                anime.getAnimeId()
        );

        mockMvc.perform(put("/api/admin/mappings/anime")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.mappingId").value(mapping.getMappingId()))
                .andExpect(jsonPath("$.data.animeId").value(anime.getAnimeId()));

        // 验证数据库中的关联
        Mapping updatedMapping = mappingRepository.findById(mapping.getMappingId()).orElseThrow();
        assertNotNull(updatedMapping.getAnime());
        assertEquals(anime.getAnimeId(), updatedMapping.getAnime().getAnimeId());
    }

    @Test
    public void testUpdateMappingAnime_UnlinkMapping() throws Exception {
        // 准备已关联的 mapping
        Anime anime = createAnime("原动画");
        anime = animeRepository.save(anime);

        Mapping mapping = createMapping(Platform.MyAnimeList, "12345");
        mapping.setAnime(anime);
        mapping = mappingRepository.save(mapping);

        UpdateMappingAnimeRequest request = new UpdateMappingAnimeRequest(
                mapping.getMappingId(),
                null  // null 表示解除关联
        );

        mockMvc.perform(put("/api/admin/mappings/anime")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.mappingId").value(mapping.getMappingId()));

        // 验证数据库中的关联已解除
        Mapping updatedMapping = mappingRepository.findById(mapping.getMappingId()).orElseThrow();
        assertNull(updatedMapping.getAnime());
    }

    @Test
    public void testUpdateMappingAnime_ChangeMappingAnime() throws Exception {
        // 准备原动画和目标动画
        Anime oldAnime = createAnime("原动画");
        oldAnime = animeRepository.save(oldAnime);

        Anime newAnime = createAnime("新动画");
        newAnime = animeRepository.save(newAnime);

        // 准备已关联到原动画的 mapping
        Mapping mapping = createMapping(Platform.MyAnimeList, "12345");
        mapping.setAnime(oldAnime);
        mapping = mappingRepository.save(mapping);

        UpdateMappingAnimeRequest request = new UpdateMappingAnimeRequest(
                mapping.getMappingId(),
                newAnime.getAnimeId()
        );

        mockMvc.perform(put("/api/admin/mappings/anime")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.animeId").value(newAnime.getAnimeId()));

        // 验证数据库中的关联已更改
        Mapping updatedMapping = mappingRepository.findById(mapping.getMappingId()).orElseThrow();
        assertEquals(newAnime.getAnimeId(), updatedMapping.getAnime().getAnimeId());
    }

    @Test
    public void testUpdateMappingAnime_MappingNotFound() throws Exception {
        UpdateMappingAnimeRequest request = new UpdateMappingAnimeRequest(999L, null);

        mockMvc.perform(put("/api/admin/mappings/anime")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    public void testUpdateMappingAnime_AnimeNotFound() throws Exception {
        // 准备 mapping
        Mapping mapping = createMapping(Platform.MyAnimeList, "12345");
        mapping = mappingRepository.save(mapping);

        UpdateMappingAnimeRequest request = new UpdateMappingAnimeRequest(
                mapping.getMappingId(),
                999L  // 不存在的动画 ID
        );

        mockMvc.perform(put("/api/admin/mappings/anime")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    public void testDeleteMapping_Success() throws Exception {
        // 准备 mapping
        Mapping mapping = createMapping(Platform.MyAnimeList, "12345");
        mapping = mappingRepository.save(mapping);

        Long mappingId = mapping.getMappingId();

        mockMvc.perform(delete("/api/admin/mappings/" + mappingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 验证数据库中已删除
        assertFalse(mappingRepository.existsById(mappingId));
    }

    @Test
    public void testDeleteMapping_WithAnimeAssociation() throws Exception {
        // 准备关联了动画的 mapping
        Anime anime = createAnime("关联动画");
        anime = animeRepository.save(anime);

        Mapping mapping = createMapping(Platform.MyAnimeList, "12345");
        mapping.setAnime(anime);
        mapping = mappingRepository.save(mapping);

        Long mappingId = mapping.getMappingId();

        mockMvc.perform(delete("/api/admin/mappings/" + mappingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 验证数据库中已删除
        assertFalse(mappingRepository.existsById(mappingId));

        // 验证动画仍然存在
        assertTrue(animeRepository.existsById(anime.getAnimeId()));
    }

    @Test
    public void testDeleteMapping_NotFound() throws Exception {
        mockMvc.perform(delete("/api/admin/mappings/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    public void testCreateMapping_Success() throws Exception {
        // Mock FetchService
        AbstractAnimeFetchService mockFetchServiceImpl = mock(AbstractAnimeFetchService.class);
        Mapping mockedMapping = createMapping(Platform.MyAnimeList, "12345");
        mockedMapping.setRawScore(8.5);

        when(fetchService.getFetchService(Platform.MyAnimeList)).thenReturn(mockFetchServiceImpl);
        when(mockFetchServiceImpl.fetchAndSaveMapping("12345")).thenReturn(mockedMapping);

        mockMvc.perform(post("/api/admin/mappings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"platform":"MyAnimeList","platformId":"12345"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.platformKey.platform").value("MyAnimeList"))
                .andExpect(jsonPath("$.data.platformKey.platformId").value("12345"))
                .andExpect(jsonPath("$.data.platform").doesNotExist())
                .andExpect(jsonPath("$.data.platformId").doesNotExist());

        verify(fetchService, atLeast(1)).getFetchService(Platform.MyAnimeList);
        verify(mockFetchServiceImpl, times(1)).fetchAndSaveMapping("12345");
    }

    @Test
    public void testCreateMapping_AlreadyExists() throws Exception {
        // 先创建一个 mapping
        Mapping existingMapping = createMapping(Platform.MyAnimeList, "12345");
        mappingRepository.save(existingMapping);

        mockMvc.perform(post("/api/admin/mappings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"platform":"MyAnimeList","platformId":"12345"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("ALREADY_EXISTS"));
    }

    @Test
    public void testSearchMappings_ReturnsSearchDataWithExistingIds() throws Exception {
        // 已关联、未关联和库中没有的三种条目
        Anime anime = animeRepository.save(createAnime("葬送のフリーレン"));
        Mapping linkedMapping = createMapping(Platform.Bangumi, "100");
        linkedMapping.setAnime(anime);
        linkedMapping = mappingRepository.save(linkedMapping);
        Mapping unlinkedMapping = mappingRepository.save(createMapping(Platform.Bangumi, "200"));

        AbstractAnimeFetchService mockFetchServiceImpl = mock(AbstractAnimeFetchService.class);
        when(fetchService.getFetchService(Platform.Bangumi)).thenReturn(mockFetchServiceImpl);
        when(mockFetchServiceImpl.search("葬送")).thenReturn(List.of(
                createFetchedMapping("100", "葬送のフリーレン", 8.1),
                createFetchedMapping("200", "葬送のフリーレン 第2期", 8.3),
                createFetchedMapping("300", "葬送のフリーレン 特別編", null)
        ));

        // 关键词去掉首尾空白后再搜索
        mockMvc.perform(get("/api/admin/mappings/search")
                        .param("platform", "Bangumi")
                        .param("keyword", " 葬送 "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].mappingId").value(linkedMapping.getMappingId()))
                .andExpect(jsonPath("$.data[0].animeId").value(anime.getAnimeId()))
                // 标题和评分取自搜索结果，不取库中数据
                .andExpect(jsonPath("$.data[0].mappingInfo.title.titleNative").value("葬送のフリーレン"))
                .andExpect(jsonPath("$.data[0].rawScore").value(8.1))
                .andExpect(jsonPath("$.data[1].mappingId").value(unlinkedMapping.getMappingId()))
                .andExpect(jsonPath("$.data[1].animeId").value(nullValue()))
                .andExpect(jsonPath("$.data[2].mappingId").value(nullValue()))
                .andExpect(jsonPath("$.data[2].platformKey.platformId").value("300"));

        // 搜索不保存任何 Mapping
        assertEquals(2, mappingRepository.count());
    }

    @Test
    public void testSearchMappings_BlankKeyword() throws Exception {
        mockMvc.perform(get("/api/admin/mappings/search")
                        .param("platform", "Bangumi")
                        .param("keyword", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));

        verify(fetchService, never()).getFetchService(any());
    }

    // 辅助方法：创建搜索结果
    private FetchedMapping createFetchedMapping(String platformId, String titleNative, Double rawScore) {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative(titleNative);
        MappingInfo mappingInfo = new MappingInfo(titles, "https://example.com/" + platformId + ".jpg",
                LocalDate.of(2026, 1, 16));
        return new FetchedMapping(platformId, mappingInfo, rawScore, 500L, 1000L);
    }

    // 辅助方法：创建测试用的 Anime
    private Anime createAnime(String titleNative) {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative(titleNative);

        Anime anime = new Anime();
        anime.setTitle(titles);
        anime.setStartDate(LocalDate.of(2024, 1, 15));
        anime.setReviewStatus(ReviewStatus.APPROVED);
        return anime;
    }

    // 辅助方法：创建测试用的 Mapping
    private Mapping createMapping(Platform platform, String platformId) {
        AnimeTitles titles = new AnimeTitles();
        titles.setTitleNative("Test Anime");
        MappingInfo mappingInfo = new MappingInfo(titles, null, null);
        return new Mapping(new PlatformKey(platform, platformId), mappingInfo);
    }
}
