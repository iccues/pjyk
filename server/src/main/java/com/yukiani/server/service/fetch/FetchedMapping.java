package com.yukiani.server.service.fetch;

import com.yukiani.server.entity.MappingInfo;

/**
 * 平台条目解析后的统一结果，用于构造 Mapping。
 *
 * @param platformId    平台侧 platformId；缺失时为 {@code null}
 * @param info          标题、封面和开播日期快照
 * @param rawScore      平台原始评分；无有效评分时为 {@code null}
 * @param rawPopularity 平台原始热度；缺失时为 0
 */
public record FetchedMapping(String platformId, MappingInfo info, Double rawScore, double rawPopularity) {
}
