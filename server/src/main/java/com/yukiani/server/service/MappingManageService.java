package com.yukiani.server.service;

import com.yukiani.server.entity.Anime;
import com.yukiani.server.entity.Mapping;
import com.yukiani.server.entity.MappingInfo;
import com.yukiani.server.entity.Platform;
import com.yukiani.server.entity.PlatformKey;
import com.yukiani.server.exception.FetchFailedException;
import com.yukiani.server.exception.ResourceAlreadyExistsException;
import com.yukiani.server.exception.ResourceNotFoundException;
import com.yukiani.server.repo.AnimeRepository;
import com.yukiani.server.repo.MappingRepository;
import com.yukiani.server.service.fetch.AbstractAnimeFetchService;
import com.yukiani.server.service.fetch.FetchService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 处理管理端平台 Mapping 的查询、关联、创建和删除。
 */
@Service
public class MappingManageService {

    @Resource
    AnimeRepository animeRepository;

    @Resource
    MappingRepository mappingRepository;

    @Resource
    FetchService fetchService;

    @Resource
    AnimeAggregationService animeAggregationService;

    public List<Mapping> getUnmappedMappingList() {
        return mappingRepository.findAllByAnimeIsNull();
    }

    /**
     * 将 Mapping 关联到目标动画，或在 animeId 为空时解除关联。
     *
     * @param animeId   目标动画的 animeId；为空时解除关联
     * @throws ResourceNotFoundException Mapping 或目标动画不存在时抛出
     */
    @Transactional
    public Mapping updateMappingAnime(Long mappingId, Long animeId) {
        Mapping mapping = mappingRepository.findById(mappingId)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping", mappingId));

        Anime currentAnime = mapping.getAnime();

        if (currentAnime != null) {
            animeAggregationService.removeMappingWithMetrics(currentAnime, mapping);
        }

        if (animeId != null) {
            Anime targetAnime = animeRepository.findById(animeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Anime", animeId));
            animeAggregationService.addMappingWithMetrics(targetAnime, mapping);
        }

        return mappingRepository.save(mapping);
    }

    /**
     * 删除 Mapping，并刷新原关联动画的聚合数据。
     *
     * @throws ResourceNotFoundException Mapping 不存在时抛出
     */
    @Transactional
    public void deleteMapping(Long mappingId) {
        Mapping mapping = mappingRepository.findById(mappingId)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping", mappingId));

        Anime relatedAnime = mapping.getAnime();

        if (relatedAnime != null) {
            animeAggregationService.removeMappingWithMetrics(relatedAnime, mapping);
        }

        mappingRepository.delete(mapping);
    }

    /**
     * 从外部平台即时抓取并创建 Mapping。
     *
     * @throws ResourceAlreadyExistsException 相同平台 Mapping 已存在时抛出
     */
    public Mapping createMapping(PlatformKey platformKey) {
        Mapping existingMapping = mappingRepository.findByPlatformKey(platformKey);

        if (existingMapping != null) {
            throw new ResourceAlreadyExistsException("Mapping",
                    platformKey.getPlatform().name() + " - " + platformKey.getPlatformId());
        }

        AbstractAnimeFetchService fetchServiceImpl = fetchService.getFetchService(platformKey.getPlatform());
        return fetchServiceImpl.fetchAndSaveMapping(platformKey.getPlatformId());
    }

    /**
     * 按关键词搜索平台条目，并带上库中已有的同一条目的 mappingId 和 animeId。
     *
     * @throws IllegalArgumentException 关键词为空时抛出
     * @throws FetchFailedException     平台请求或数据处理失败时抛出
     */
    public List<MappingSearchResult> searchMappings(Platform platform, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("搜索关键词不能为空");
        }
        AbstractAnimeFetchService fetchServiceImpl = fetchService.getFetchService(platform);
        return fetchServiceImpl.search(keyword.strip()).stream()
                .map(fetched -> {
                    PlatformKey platformKey = new PlatformKey(platform, fetched.platformId());
                    Mapping existing = mappingRepository.findByPlatformKey(platformKey);
                    return new MappingSearchResult(
                            platformKey,
                            fetched.rawScore(),
                            fetched.info(),
                            existing == null ? null : existing.getMappingId(),
                            existing == null ? null : existing.getAnimeId()
                    );
                })
                .toList();
    }

    /**
     * 平台搜索结果。
     *
     * @param mappingId 库中已有的同一条目的 mappingId；没有时为 {@code null}
     * @param animeId   库中已有的同一条目关联的 animeId；没有或未关联时为 {@code null}
     */
    public record MappingSearchResult(
            PlatformKey platformKey,
            Double rawScore,
            MappingInfo mappingInfo,
            Long mappingId,
            Long animeId
    ) {
    }
}
