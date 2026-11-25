<script setup lang="ts">
import Taro, { useLoad, useShareAppMessage } from "@tarojs/taro";
import { ref, watch } from "vue";

import AnimeBrowser from "@/components/AnimeBrowser.vue";
import type { ListLayout } from "@/constants/filters";
import {
  describeListFilters,
  listPageUrl,
  parseListFilters,
  parseListLayout,
  type ListFilters,
} from "@/utils/filters";

// 解析页面参数前的占位值
const filters = ref<ListFilters>({ sortBy: "SCORE" });
const layout = ref<ListLayout>("grid");
const loaded = ref(false);

// 导航栏标题随筛选变化
watch(filters, (value) => {
  void Taro.setNavigationBarTitle({ title: describeListFilters(value) });
});

useLoad((options: Record<string, string | undefined>) => {
  filters.value = parseListFilters(options);
  layout.value = parseListLayout(options);
  loaded.value = true;
});

useShareAppMessage(() => ({
  title: `${describeListFilters(filters.value)} - 有希计划`,
  path: listPageUrl(filters.value, layout.value),
}));
</script>

<template>
  <AnimeBrowser v-if="loaded" v-model:filters="filters" v-model:layout="layout" />
</template>
