<script setup lang="ts">
import { computed, ref, watch } from "vue";

import { SEASON_OPTIONS, YEAR_OPTIONS } from "@/constants/filters";
import type { ListFilters } from "@/utils/filters";
import { formatSeason } from "@/utils/season";

const filters = defineModel<ListFilters>("filters", { required: true });

// 全部年份时季度列只保留全部季度
const seasonOptionsOf = (yearIndex: number) =>
  YEAR_OPTIONS[yearIndex]?.value == null ? SEASON_OPTIONS.slice(0, 1) : SEASON_OPTIONS;

// 两列当前停留的位置
const columns = ref<[number, number]>([0, 0]);

const resetColumns = () => {
  const yearIndex = Math.max(
    YEAR_OPTIONS.findIndex((option) => option.value === filters.value.year),
    0,
  );
  const seasonIndex = Math.max(
    seasonOptionsOf(yearIndex).findIndex((option) => option.value === filters.value.season),
    0,
  );
  columns.value = [yearIndex, seasonIndex];
};

watch(() => [filters.value.year, filters.value.season], resetColumns, { immediate: true });

const range = computed(() => [
  YEAR_OPTIONS.map((option) => option.label),
  seasonOptionsOf(columns.value[0]).map((option) => option.label),
]);

const label = computed(() => {
  const { year, season } = filters.value;
  if (year == null) return "全部年份";
  return season ? formatSeason(year, season) : `${year}年`;
});

// 滚动年份列时刷新季度列
const onColumnChange = (event: { detail: { column: number; value: number } }) => {
  const { column, value } = event.detail;
  if (column === 0) {
    const seasonIndex = columns.value[1] < seasonOptionsOf(value).length ? columns.value[1] : 0;
    columns.value = [value, seasonIndex];
  } else {
    columns.value = [columns.value[0], value];
  }
};

const onChange = (event: { detail: { value: number[] } }) => {
  const [yearIndex = 0, seasonIndex = 0] = event.detail.value;
  const year = YEAR_OPTIONS[yearIndex]?.value;
  const season = year != null ? SEASON_OPTIONS[seasonIndex]?.value : undefined;
  if (year !== filters.value.year || season !== filters.value.season) {
    filters.value = { ...filters.value, year, season };
  } else {
    resetColumns();
  }
};
</script>

<template>
  <picker
    mode="multiSelector"
    :range="range"
    :value="columns"
    @columnchange="onColumnChange"
    @change="onChange"
    @cancel="resetColumns"
  >
    <view
      class="flex h-7.5 items-center gap-1 rounded-lg bg-gray-100 pr-1.5 pl-2.5 text-[26px] font-semibold whitespace-nowrap text-gray-900"
    >
      <text>{{ label }}</text>
      <view class="icon-[material-symbols--keyboard-arrow-down-rounded] size-4.5 shrink-0" />
    </view>
  </picker>
</template>
