<script setup lang="ts">
import Taro, { useLoad, useReachBottom } from "@tarojs/taro";
import { ref } from "vue";

import AnimeFilterBar from "@/components/AnimeFilterBar.vue";
import AnimeGrid from "@/components/AnimeGrid.vue";
import { usePagedAnimeList } from "@/composables/usePagedAnimeList";
import { GetAnimeListDocument } from "@/graphql/generated/graphql";
import { request } from "@/graphql/request";
import { describeListFilters, parseListFilters, type ListFilters } from "@/utils/filters";

const PAGE_SIZE = 30;

const filters = ref<ListFilters>({ sortBy: "SCORE" });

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

const applyFilters = (next: ListFilters) => {
  filters.value = next;
  void Taro.setNavigationBarTitle({ title: describeListFilters(next) });
  void reset();
};

// 切换筛选时回到顶部
const changeFilters = (next: ListFilters) => {
  void Taro.pageScrollTo({ scrollTop: 0, duration: 0 });
  applyFilters(next);
};

useLoad((options: Record<string, string | undefined>) => {
  applyFilters(parseListFilters(options));
});

useReachBottom(() => {
  void loadMore();
});
</script>

<template>
  <AnimeFilterBar :filters="filters" :total="total" @update:filters="changeFilters" />

  <view class="px-5 pt-4 pb-8">
    <AnimeGrid
      :items="items"
      :total="total"
      :loading="loading"
      :finished="finished"
      :error="error"
      @retry="retry"
    />
  </view>
</template>
