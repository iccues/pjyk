<script setup lang="ts">
import Taro, { useLoad, useReachBottom } from "@tarojs/taro";
import { ref } from "vue";

import AnimeCard from "@/components/AnimeCard.vue";
import AnimeCardSkeleton from "@/components/AnimeCardSkeleton.vue";
import AnimeFilterBar from "@/components/AnimeFilterBar.vue";
import { usePagedAnimeList } from "@/composables/usePagedAnimeList";
import { GetAnimeListDocument } from "@/graphql/generated/graphql";
import { request } from "@/graphql/request";
import { describeListFilters, parseListFilters, type ListFilters } from "@/utils/filters";
import { formatInteger } from "@/utils/format";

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
    <view
      v-if="error && items.length === 0"
      class="py-20 text-center text-[30px] text-red-600"
      @tap="retry"
    >
      {{ error }}，点击重试
    </view>

    <view v-else-if="loading && items.length === 0" class="grid grid-cols-3 gap-x-2.5 gap-y-4">
      <AnimeCardSkeleton v-for="index in 9" :key="index" />
    </view>

    <view v-else-if="items.length === 0" class="py-20 text-center text-[30px] text-gray-600">
      暂无数据
    </view>

    <template v-else>
      <view class="grid grid-cols-3 gap-x-2.5 gap-y-4">
        <AnimeCard v-for="anime in items" :key="anime.animeId" :anime="anime" />
      </view>

      <view v-if="error" class="pt-8 text-center text-[26px] text-red-600" @tap="retry">
        加载失败，点击重试
      </view>
      <view v-else class="pt-8 text-center text-[26px] text-gray-400">
        {{ finished ? `共 ${formatInteger(total)} 部` : "加载中…" }}
      </view>
    </template>
  </view>
</template>
