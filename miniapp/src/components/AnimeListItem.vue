<script setup lang="ts">
import { computed, ref } from "vue";

import type { AnimeItemFragment, SortBy } from "@/graphql/generated/graphql";
import { formatWan } from "@/utils/format";
import { openPage } from "@/utils/navigation";
import { getDisplayTitle } from "@/utils/title";

const props = defineProps<{
  anime: AnimeItemFragment;
  rank: number;
  sortBy: SortBy;
}>();

const title = computed(() => getDisplayTitle(props.anime.title));

// 封面是否加载失败
const coverFailed = ref(false);

const isPopularity = computed(() => props.sortBy === "POPULARITY");

const score = computed(() => props.anime.averageScore?.toFixed(1));

// 右侧大号数据：按热度排序时显示万为单位的热度，否则显示评分
const highlight = computed(() => {
  if (isPopularity.value) {
    return props.anime.popularity != null ? formatWan(props.anime.popularity) : undefined;
  }
  return score.value ? { value: score.value, unit: "" } : undefined;
});

// 开播日期和另一项数据，例如 2024-10-03 · 热度 121.5万
const meta = computed(() => {
  const parts: string[] = [];
  if (props.anime.startDate) parts.push(props.anime.startDate);
  if (isPopularity.value) {
    if (score.value) parts.push(`评分 ${score.value}`);
  } else if (props.anime.popularity != null) {
    const { value, unit } = formatWan(props.anime.popularity);
    parts.push(`热度 ${value}${unit}`);
  }
  return parts.join(" · ");
});

// 前三名角标用金、银、铜底色
const badgeClass = computed(() => {
  switch (props.rank) {
    case 1:
      return "bg-amber-500";
    case 2:
      return "bg-slate-400";
    case 3:
      return "bg-orange-600";
    default:
      return "bg-[rgba(0,0,0,0.55)]";
  }
});

const openDetail = () => {
  openPage(`/pages/anime/index?animeId=${props.anime.animeId}`);
};
</script>

<template>
  <view class="flex items-center gap-3 py-2" @tap="openDetail">
    <view class="w-15 shrink-0">
      <!-- 用 padding 撑出 1:1.4 的封面比例 -->
      <view
        class="relative h-0 w-full overflow-hidden rounded-lg bg-gray-100 pt-[140%] shadow-[0_0_0_2px_rgba(16,24,40,0.1)]"
      >
        <!-- 封面缺失或加载失败时只显示底色 -->
        <image
          v-if="anime.coverImage && !coverFailed"
          class="absolute inset-0 h-full w-full"
          :src="anime.coverImage"
          mode="aspectFill"
          :lazy-load="true"
          @error="coverFailed = true"
        />

        <!-- 左上角排名角标 -->
        <view
          class="font-number absolute top-0 left-0 flex h-5.5 min-w-5.5 items-center justify-center rounded-br-lg px-1.5 text-[24px] leading-none font-bold text-white tabular-nums"
          :class="badgeClass"
        >
          {{ rank }}
        </view>
      </view>
    </view>

    <view class="min-w-0 flex-1">
      <view
        class="line-clamp-2 text-[30px] leading-[1.4] font-semibold wrap-break-word text-gray-900"
      >
        {{ title }}
      </view>
      <view v-if="meta" class="mt-1.5 truncate text-[24px] text-gray-400 tabular-nums">
        {{ meta }}
      </view>
    </view>

    <!-- 评分或热度 -->
    <view class="shrink-0 text-right">
      <view
        v-if="highlight"
        class="font-number text-[40px] leading-none font-bold tabular-nums"
        :class="isPopularity ? 'text-rose-500' : 'text-indigo-600'"
      >
        {{ highlight.value
        }}<text v-if="highlight.unit" class="ml-0.5 text-[24px]">{{ highlight.unit }}</text>
      </view>
      <view v-else class="text-[32px] leading-none text-gray-400">—</view>
      <view class="mt-1.5 text-[22px] text-gray-400">{{ isPopularity ? "热度" : "评分" }}</view>
    </view>
  </view>
</template>
