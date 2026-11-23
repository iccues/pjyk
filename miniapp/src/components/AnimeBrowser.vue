<script setup lang="ts">
import Taro, { useReachBottom } from "@tarojs/taro";
import { watch } from "vue";

import { usePagedAnimeList } from "@/composables/usePagedAnimeList";
import type { ListLayout } from "@/constants/filters";
import { GetAnimeListDocument } from "@/graphql/generated/graphql";
import { request } from "@/graphql/request";
import type { ListFilters } from "@/utils/filters";

import AnimeFilterBar from "./AnimeFilterBar.vue";
import AnimeList from "./AnimeList.vue";

const PAGE_SIZE = 30;

const filters = defineModel<ListFilters>("filters", { required: true });
const layout = defineModel<ListLayout>("layout", { required: true });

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

// 筛选变化时回到顶部并重新加载
watch(filters, () => {
  void Taro.pageScrollTo({ scrollTop: 0, duration: 0 });
  void reset();
});

// 布局变化时回到顶部，不重新请求
watch(layout, () => {
  void Taro.pageScrollTo({ scrollTop: 0, duration: 0 });
});

void reset();

useReachBottom(() => {
  void loadMore();
});
</script>

<template>
  <AnimeFilterBar v-model:filters="filters" v-model:layout="layout" :total="total" />

  <view class="px-5 pt-4 pb-8">
    <AnimeList
      :items="items"
      :total="total"
      :loading="loading"
      :finished="finished"
      :error="error"
      :layout="layout"
      :sort-by="filters.sortBy"
      @retry="retry"
    />
  </view>
</template>
