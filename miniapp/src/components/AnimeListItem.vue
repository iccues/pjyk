<script setup lang="ts">
import { computed } from "vue";

import type { AnimeItemFragment } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/format";
import { openPage } from "@/utils/navigation";

const props = defineProps<{
  anime: AnimeItemFragment;
  rank: number;
}>();

const title = computed(() => props.anime.title.titleCn || props.anime.title.titleNative || "");

// 开播日期和人气，例如 2024-10-03 · 人气 1,215,028
const meta = computed(() => {
  const parts: string[] = [];
  if (props.anime.startDate) parts.push(props.anime.startDate);
  if (props.anime.popularity != null) parts.push(`人气 ${formatInteger(props.anime.popularity)}`);
  return parts.join(" · ");
});

// 前三名用金、银、铜色
const rankClass = computed(() => {
  switch (props.rank) {
    case 1:
      return "text-amber-500";
    case 2:
      return "text-slate-400";
    case 3:
      return "text-orange-600";
    default:
      return "text-gray-400";
  }
});

const openDetail = () => {
  openPage(`/pages/anime/index?animeId=${props.anime.animeId}`);
};
</script>

<template>
  <view class="flex items-center gap-3 py-3" @tap="openDetail">
    <view
      class="font-number w-8 shrink-0 text-center text-[32px] font-bold tabular-nums"
      :class="rankClass"
    >
      {{ rank }}
    </view>

    <view class="w-14 shrink-0">
      <!-- 用 padding 撑出 1:1.4 的封面比例 -->
      <view
        class="relative h-0 w-full overflow-hidden rounded-lg bg-gray-100 pt-[140%] shadow-[0_0_0_2px_rgba(16,24,40,0.1)]"
      >
        <image
          v-if="anime.coverImage"
          class="absolute inset-0 h-full w-full"
          :src="anime.coverImage"
          mode="aspectFill"
          :lazy-load="true"
        />
      </view>
    </view>

    <view class="min-w-0 flex-1">
      <view
        class="line-clamp-2 text-[30px] leading-[1.4] font-semibold wrap-break-word text-gray-900"
      >
        {{ title }}
      </view>

      <!-- 评分、开播日期、人气 -->
      <view class="mt-1.5 flex items-baseline gap-2">
        <text
          v-if="anime.averageScore != null"
          class="font-number shrink-0 text-[36px] leading-none font-bold text-indigo-600 tabular-nums"
        >
          {{ anime.averageScore.toFixed(1) }}
        </text>
        <text v-else class="shrink-0 text-[28px] text-gray-400">—</text>
        <text v-if="meta" class="min-w-0 truncate text-[24px] text-gray-400 tabular-nums">
          {{ meta }}
        </text>
      </view>
    </view>
  </view>
</template>
