<script setup lang="ts">
import Taro, { useReachBottom } from "@tarojs/taro";
import { ref, watch } from "vue";

import { usePagedAnimeList } from "@/composables/usePagedAnimeList";
import { GetAnimeListDocument } from "@/graphql/generated/graphql";
import { request } from "@/graphql/request";
import type { ListFilters } from "@/utils/filters";

import AnimeFilterBar from "./AnimeFilterBar.vue";
import AnimeGrid from "./AnimeGrid.vue";

const PAGE_SIZE = 30;

const props = defineProps<{
  initialFilters: ListFilters;
}>();

const emit = defineEmits<{ change: [filters: ListFilters] }>();

const filters = ref<ListFilters>(props.initialFilters);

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

watch(filters, (value) => emit("change", value), { immediate: true });

void reset();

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
