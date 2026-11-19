<script setup lang="ts">
import AnimeBrowser from "@/components/AnimeBrowser.vue";
import type { ListFilters } from "@/utils/filters";

// 默认为全部年份按评分排序，列表布局
const initialFilters: ListFilters = { sortBy: "SCORE" };
</script>

<template>
  <AnimeBrowser :initial-filters="initialFilters" initial-layout="list" />
</template>
