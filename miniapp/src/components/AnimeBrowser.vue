<script setup lang="ts">
import Taro, { useReachBottom } from "@tarojs/taro";
import { ref, watch } from "vue";

import { usePagedAnimeList } from "@/composables/usePagedAnimeList";
import type { ListLayout } from "@/constants/filters";
import { GetAnimeListDocument } from "@/graphql/generated/graphql";
import { request } from "@/graphql/request";
import type { ListFilters } from "@/utils/filters";

import AnimeFilterBar from "./AnimeFilterBar.vue";
import AnimeList from "./AnimeList.vue";

const PAGE_SIZE = 30;

const props = withDefaults(
  defineProps<{
    initialFilters: ListFilters;
    initialLayout?: ListLayout;
  }>(),
  { initialLayout: "grid" },
);

const emit = defineEmits<{ change: [filters: ListFilters] }>();

const filters = ref<ListFilters>(props.initialFilters);
const layout = ref<ListLayout>(props.initialLayout);

const { items, total, loading, error, finished, reset, loadMore, retry } = usePagedAnimeList(
  async (pageNumber) => {
    const data = await request(GetAnimeListDocument, {
      ...filters.value,
      pageNumber,
      pageSize: PAGE_SIZE,
    });
    return data.animeList;
  },
);

// 切换筛选时回到顶部并重新加载
const changeFilters = (next: ListFilters) => {
  void Taro.pageScrollTo({ scrollTop: 0, duration: 0 });
  filters.value = next;
  void reset();
};

// 切换布局时回到顶部，不重新请求
const changeLayout = (next: ListLayout) => {
  void Taro.pageScrollTo({ scrollTop: 0, duration: 0 });
  layout.value = next;
};

watch(filters, (value) => emit("change", value), { immediate: true });

void reset();

useReachBottom(() => {
  void loadMore();
});
</script>

<template>
  <AnimeFilterBar
    :filters="filters"
    :layout="layout"
    :total="total"
    @update:filters="changeFilters"
    @update:layout="changeLayout"
  />

  <view class="px-5 pt-4 pb-8">
    <AnimeList
      :items="items"
      :total="total"
      :loading="loading"
      :finished="finished"
      :error="error"
      :layout="layout"
      @retry="retry"
    />
  </view>
</template>
