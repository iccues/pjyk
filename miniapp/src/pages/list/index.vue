<script setup lang="ts">
import Taro, { useLoad } from "@tarojs/taro";
import { ref } from "vue";

import AnimeBrowser from "@/components/AnimeBrowser.vue";
import { describeListFilters, parseListFilters, type ListFilters } from "@/utils/filters";

const initialFilters = ref<ListFilters>();

// 导航栏标题随筛选变化
const updateTitle = (filters: ListFilters) => {
  void Taro.setNavigationBarTitle({ title: describeListFilters(filters) });
};

useLoad((options: Record<string, string | undefined>) => {
  initialFilters.value = parseListFilters(options);
});
</script>

<template>
  <AnimeBrowser v-if="initialFilters" :initial-filters="initialFilters" @change="updateTitle" />
</template>
