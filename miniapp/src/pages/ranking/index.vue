<script setup lang="ts">
import { useShareAppMessage } from "@tarojs/taro";
import { ref } from "vue";

import AnimeBrowser from "@/components/AnimeBrowser.vue";
import type { ListLayout } from "@/constants/filters";
import { describeListFilters, listPageUrl, type ListFilters } from "@/utils/filters";

// 默认为全部年份按评分排序，列表布局
const filters = ref<ListFilters>({ sortBy: "SCORE" });
const layout = ref<ListLayout>("list");

// 分享为带当前筛选和布局的列表页
useShareAppMessage(() => ({
  title: `${describeListFilters(filters.value)} - 有希计划`,
  path: listPageUrl(filters.value, layout.value),
}));
</script>

<template>
  <AnimeBrowser v-model:filters="filters" v-model:layout="layout" />
</template>
