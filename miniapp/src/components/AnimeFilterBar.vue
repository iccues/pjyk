<script setup lang="ts">
import { SORT_BY_LABELS } from "@/constants/filters";
import type { ListFilters } from "@/utils/filters";
import { formatInteger } from "@/utils/format";

import SeasonPicker from "./SeasonPicker.vue";

const filters = defineModel<ListFilters>("filters", { required: true });

defineProps<{
  total: number;
}>();

// 在评分和人气之间切换
const toggleSortBy = () => {
  const sortBy = filters.value.sortBy === "SCORE" ? "POPULARITY" : "SCORE";
  filters.value = { ...filters.value, sortBy };
};
</script>

<template>
  <!-- 固定在顶部，下方占位撑出同样高度 -->
  <view
    class="fixed inset-x-0 top-0 z-10 flex h-11 items-center gap-1.5 border-b border-gray-200 bg-white px-5"
  >
    <SeasonPicker v-model:filters="filters" />

    <view
      class="flex h-7.5 shrink-0 items-center gap-2 rounded-lg bg-gray-100 px-2.5 text-[26px] font-semibold whitespace-nowrap text-gray-900"
      @tap="toggleSortBy"
    >
      <text>{{ SORT_BY_LABELS[filters.sortBy] }}</text>
      <!-- 上下两个箭头 -->
      <view class="flex flex-col items-center gap-0.5">
        <view class="mt-0.5 size-1 transform-[rotate(45deg)] border-t-[3px] border-l-[3px]" />
        <view class="mb-0.5 size-1 transform-[rotate(45deg)] border-r-[3px] border-b-[3px]" />
      </view>
    </view>

    <text
      v-if="total > 0"
      class="ml-auto shrink-0 text-[26px] whitespace-nowrap text-gray-500 tabular-nums"
    >
      共 {{ formatInteger(total) }} 部
    </text>
  </view>
  <view class="h-11" />
</template>
