<script setup lang="ts">
import { useLoad, useShareAppMessage } from "@tarojs/taro";
import { computed, ref, shallowRef } from "vue";

import AnimeShelf from "@/components/AnimeShelf.vue";
import { GetHomeAnimeRowsDocument, type GetHomeAnimeRowsQuery } from "@/graphql/generated/graphql";
import { errorMessage, request } from "@/graphql/request";
import { listPageUrl } from "@/utils/filters";
import { formatSeason, seasonOfMonth } from "@/utils/season";

// 按当前月份确定年份和季度
const now = new Date();
const currentYear = now.getFullYear();
const currentSeason = seasonOfMonth(now.getMonth() + 1);
// 1 月季度时年度最佳取上一年
const yearlyBestYear = currentSeason === "WINTER" ? currentYear - 1 : currentYear;
const seasonName = formatSeason(currentYear, currentSeason);

const data = shallowRef<GetHomeAnimeRowsQuery>();
const loading = ref(true);
const error = ref<string>();

const load = async () => {
  loading.value = true;
  error.value = undefined;
  try {
    data.value = await request(GetHomeAnimeRowsDocument, {
      currentYear,
      currentSeason,
      yearlyBestYear,
    });
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
};

const rows = computed(() => [
  {
    key: "seasonBest",
    title: `${seasonName}最佳`,
    moreUrl: listPageUrl({ year: currentYear, season: currentSeason }),
    animeList: data.value?.seasonBest.content,
  },
  {
    key: "seasonPopular",
    title: `${seasonName}最热`,
    moreUrl: listPageUrl({ year: currentYear, season: currentSeason, sortBy: "POPULARITY" }),
    animeList: data.value?.seasonPopular.content,
  },
  {
    key: "yearlyBest",
    title: `${yearlyBestYear}年度最佳`,
    moreUrl: listPageUrl({ year: yearlyBestYear }),
    animeList: data.value?.yearlyBest.content,
  },
  {
    key: "allTimeBest",
    title: "历史最佳",
    moreUrl: listPageUrl({}),
    animeList: data.value?.allTimeBest.content,
  },
]);

useLoad(() => {
  load();
});

useShareAppMessage(() => ({
  title: "有希计划 - 动画综合评分平台",
  path: "/pages/index/index",
}));
</script>

<template>
  <view class="px-5 pt-8 pb-2 text-center">
    <view class="text-[52px] leading-tight font-bold text-gray-900">更全面的动画评分</view>
    <view class="mt-3 text-[30px] leading-relaxed text-gray-600">
      有希计划整合 Bangumi、MyAnimeList、AniList 的评分与热度数据，归一化后给出统一的综合评价。
    </view>
  </view>

  <view v-if="error && !data" class="px-5 py-10 text-center text-[30px] text-red-600" @tap="load">
    {{ error }}，点击重试
  </view>

  <view v-else class="flex flex-col gap-8 pt-5 pb-8">
    <AnimeShelf
      v-for="row in rows"
      :key="row.key"
      :title="row.title"
      :more-url="row.moreUrl"
      :anime-list="row.animeList"
      :loading="loading"
    />
  </view>
</template>
