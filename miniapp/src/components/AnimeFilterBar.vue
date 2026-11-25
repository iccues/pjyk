<script setup lang="ts">
import { SORT_BY_LABELS, type ListLayout } from "@/constants/filters";
import type { ListFilters } from "@/utils/filters";
import { formatInteger } from "@/utils/format";

import SeasonPicker from "./SeasonPicker.vue";

const filters = defineModel<ListFilters>("filters", { required: true });
const layout = defineModel<ListLayout>("layout", { required: true });

defineProps<{
  total: number;
}>();

// 在评分和人气之间切换
const toggleSortBy = () => {
  const sortBy = filters.value.sortBy === "SCORE" ? "POPULARITY" : "SCORE";
  filters.value = { ...filters.value, sortBy };
};

// 在网格和列表之间切换
const toggleLayout = () => {
  layout.value = layout.value === "grid" ? "list" : "grid";
};
</script>

<template>
  <!-- 固定在顶部，下方占位撑出同样高度 -->
  <view
    class="fixed inset-x-0 top-0 z-10 flex h-11 items-center gap-1.5 border-b border-gray-200 bg-white px-5"
  >
    <SeasonPicker v-model:filters="filters" />

    <view
      class="flex h-7.5 shrink-0 items-center gap-1.5 rounded-lg bg-gray-100 pr-2 pl-2.5 text-[26px] font-semibold whitespace-nowrap text-gray-900"
      @tap="toggleSortBy"
    >
      <text>{{ SORT_BY_LABELS[filters.sortBy] }}</text>
      <view class="icon-[material-symbols--unfold-more-rounded] size-4 shrink-0" />
    </view>

    <view class="ml-auto flex shrink-0 items-center gap-1.5">
      <text v-if="total > 0" class="text-[26px] whitespace-nowrap text-gray-500 tabular-nums">
        共 {{ formatInteger(total) }} 部
      </text>

      <!-- 显示当前布局的图标 -->
      <view
        class="flex size-7.5 items-center justify-center rounded-lg bg-gray-100 text-gray-900"
        @tap="toggleLayout"
      >
        <view
          class="size-4.5"
          :class="layout === 'grid' ? 'icon-[lucide--layout-grid]' : 'icon-[lucide--layout-list]'"
        />
      </view>
    </view>
  </view>
  <view class="h-11" />
</template>
