<script setup lang="ts">
import { Search } from "@element-plus/icons-vue";
import { getAllPlatformConfigs, getPlatformConfig } from "@pjyk-web/shared/config/platforms.ts";
import {
  ElButton,
  ElDialog,
  ElEmpty,
  ElImage,
  ElInput,
  ElMessage,
  ElOption,
  ElSelect,
  ElTag,
  vLoading,
} from "element-plus";
import { computed, ref, watch } from "vue";

import { createMapping, searchMappings, updateMappingAnime } from "@/api/mapping";
import { useAdminListPageStore } from "@/stores/adminListPageStore";
import type { AdminAnime, MappingSearchResult } from "@/types/adminAnime";

const props = defineProps<{
  /** 从动画打开时传入，添加的映射直接关联到这部动画 */
  anime?: AdminAnime | null;
  /** 从动画打开时预选的平台 */
  initialPlatform?: string;
}>();

const visible = defineModel<boolean>("visible", { required: true });

const { addMappingToAnime, addMappingToUnmapped, applyMappingChange, removeMappingFromUnmapped } =
  useAdminListPageStore();

const platformOptions = getAllPlatformConfigs().map((config) => config.name);

const platform = ref(platformOptions[0] ?? "");
const keyword = ref("");
const results = ref<MappingSearchResult[]>([]);
const searched = ref(false);
const searching = ref(false);
const pendingPlatformIds = ref(new Set<string>());

let searchController: AbortController | null = null;

const dialogTitle = computed(() => {
  if (!props.anime) return "搜索添加映射";
  const { title, startDate } = props.anime;
  const name = title.titleCn || title.titleNative;
  return startDate ? `搜索映射：${name}（${startDate}）` : `搜索映射：${name}`;
});

const handleSearch = async () => {
  const trimmedKeyword = keyword.value.trim();
  if (!platform.value) {
    ElMessage.warning("请选择平台");
    return;
  }
  if (!trimmedKeyword) {
    ElMessage.warning("请输入关键词");
    return;
  }

  // 取消上一次未完成的搜索
  searchController?.abort();
  const controller = new AbortController();
  searchController = controller;
  searching.value = true;
  try {
    results.value = await searchMappings(platform.value, trimmedKeyword, controller.signal);
    searched.value = true;
  } catch (e) {
    if (controller.signal.aborted) return;
    ElMessage.error("搜索失败: " + (e instanceof Error ? e.message : "未知错误"));
  } finally {
    if (searchController === controller) {
      searching.value = false;
    }
  }
};

// 从动画打开时，用预选平台和动画标题立即搜索
watch(visible, (isVisible) => {
  if (!isVisible || !props.anime) return;
  const { titleNative, titleCn, titleRomaji, titleEn } = props.anime.title;
  if (props.initialPlatform) platform.value = props.initialPlatform;
  keyword.value = titleNative || titleCn || titleRomaji || titleEn || "";
  if (keyword.value) handleSearch();
});

// 切换平台时用当前关键词重新搜索
const handlePlatformChange = () => {
  if (keyword.value.trim()) handleSearch();
};

const handleAdd = async (result: MappingSearchResult, linkToAnime: boolean) => {
  const { platformId } = result.platformKey;
  pendingPlatformIds.value.add(platformId);
  try {
    const newMapping = await createMapping(result.platformKey);
    addMappingToUnmapped(newMapping);
    result.mappingId = newMapping.mappingId;
    if (linkToAnime && props.anime) {
      // 关联到当前动画，失败时留在未关联映射中
      await applyMappingChange(newMapping, props.anime.animeId);
      result.animeId = newMapping.animeId;
    } else {
      ElMessage.success("已添加到未关联映射");
    }
  } catch (e) {
    ElMessage.error("添加失败: " + (e instanceof Error ? e.message : "未知错误"));
  } finally {
    pendingPlatformIds.value.delete(platformId);
  }
};

// 把库中已有的未关联映射关联到当前动画
const handleLink = async (result: MappingSearchResult) => {
  if (!props.anime || result.mappingId == null) return;
  const { animeId } = props.anime;
  const { platformId } = result.platformKey;
  pendingPlatformIds.value.add(platformId);
  try {
    const linkedMapping = await updateMappingAnime(result.mappingId, animeId);
    removeMappingFromUnmapped(linkedMapping.mappingId);
    addMappingToAnime(animeId, linkedMapping);
    result.animeId = animeId;
    ElMessage.success("映射关联成功");
  } catch (e) {
    ElMessage.error("关联失败: " + (e instanceof Error ? e.message : "未知错误"));
  } finally {
    pendingPlatformIds.value.delete(platformId);
  }
};

// 主标题优先取中文标题，副标题取与主标题不同的下一个标题
const titlesOf = (result: MappingSearchResult) => {
  const { titleCn, titleNative, titleRomaji, titleEn } = result.mappingInfo.title;
  const titles = [titleCn, titleNative, titleRomaji, titleEn].filter((title) => !!title);
  return {
    main: titles[0] ?? "",
    sub: titles.find((title) => title !== titles[0]) ?? "",
  };
};

const animeUrlOf = (result: MappingSearchResult) =>
  getPlatformConfig(result.platformKey.platform).getAnimeUrl?.(result.platformKey.platformId);

const handleClose = () => {
  searchController?.abort();
  keyword.value = "";
  results.value = [];
  searched.value = false;
  visible.value = false;
};
</script>

<template>
  <el-dialog :model-value="visible" :title="dialogTitle" width="760px" @close="handleClose">
    <div class="flex items-center gap-2">
      <el-select
        v-model="platform"
        placeholder="平台"
        style="width: 140px"
        @change="handlePlatformChange"
      >
        <el-option v-for="name in platformOptions" :key="name" :label="name" :value="name" />
      </el-select>
      <el-input
        v-model="keyword"
        placeholder="输入标题关键词，回车搜索"
        clearable
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" :icon="Search" :loading="searching" @click="handleSearch">
        搜索
      </el-button>
    </div>

    <div v-loading="searching" class="mt-4 max-h-[60vh] min-h-[120px] overflow-y-auto pr-1">
      <el-empty
        v-if="searched && results.length === 0"
        description="没有找到结果"
        :image-size="80"
      />
      <div v-else class="flex flex-col gap-2">
        <div
          v-for="result in results"
          :key="result.platformKey.platformId"
          class="flex items-center gap-3 rounded-sm border border-gray-200 px-2.5 py-1.5"
        >
          <el-image
            v-if="result.mappingInfo.coverImage"
            :src="result.mappingInfo.coverImage"
            :alt="titlesOf(result).main"
            class="h-16 w-11 shrink-0 rounded-sm"
            fit="cover"
            lazy
          />
          <div v-else class="h-16 w-11 shrink-0 rounded-sm bg-gray-100" />
          <div class="flex min-w-0 flex-1 flex-col items-start gap-0.5">
            <a
              :href="animeUrlOf(result)"
              target="_blank"
              rel="noopener noreferrer"
              title="访问平台页面"
              class="w-full truncate text-sm font-medium text-gray-900 hover:text-blue-600"
            >
              {{ titlesOf(result).main }}
            </a>
            <span class="w-full truncate text-xs text-gray-500">{{ titlesOf(result).sub }}</span>
            <span class="text-[11px] text-gray-400">{{ result.platformKey.platformId }}</span>
          </div>
          <div class="flex w-20 shrink-0 flex-col items-start">
            <span class="mb-0.5 text-[10px] leading-tight text-gray-500">开始日期</span>
            <span class="text-[11px] whitespace-nowrap text-gray-700">
              {{ result.mappingInfo.startDate ?? "-" }}
            </span>
          </div>
          <div class="flex w-10 shrink-0 flex-col items-start">
            <span class="mb-0.5 text-[10px] leading-tight text-gray-500">评分</span>
            <span class="text-xs font-semibold text-amber-500">{{ result.rawScore ?? "-" }}</span>
          </div>
          <div class="flex w-40 shrink-0 justify-end">
            <el-tag v-if="anime && result.animeId === anime.animeId" type="success" size="small">
              已关联本动画
            </el-tag>
            <el-tag v-else-if="result.animeId != null" type="info" size="small">
              已关联动画 #{{ result.animeId }}
            </el-tag>
            <el-button
              v-else-if="anime && result.mappingId != null"
              type="warning"
              size="small"
              :loading="pendingPlatformIds.has(result.platformKey.platformId)"
              title="已在未关联映射中"
              @click="handleLink(result)"
            >
              关联
            </el-button>
            <el-tag v-else-if="result.mappingId != null" type="warning" size="small">
              已在未关联映射中
            </el-tag>
            <template v-else>
              <el-button
                v-if="anime"
                size="small"
                :loading="pendingPlatformIds.has(result.platformKey.platformId)"
                title="只添加到未关联映射"
                @click="handleAdd(result, false)"
              >
                仅添加
              </el-button>
              <el-button
                type="primary"
                size="small"
                :loading="pendingPlatformIds.has(result.platformKey.platformId)"
                @click="handleAdd(result, true)"
              >
                {{ anime ? "添加并关联" : "添加" }}
              </el-button>
            </template>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>
