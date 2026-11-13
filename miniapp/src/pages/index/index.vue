<script setup lang="ts">
import { useLoad } from "@tarojs/taro";
import { computed, ref, shallowRef } from "vue";

import AnimeListRow from "@/components/AnimeListRow.vue";
import {
  GetHomeAnimeRowsDocument,
  type GetHomeAnimeRowsQuery,
  type Season,
} from "@/graphql/generated/graphql";
import { errorMessage, request } from "@/graphql/request";

const SEASON_NAME_MAP: Record<Season, string> = {
  WINTER: "1月",
  SPRING: "4月",
  SUMMER: "7月",
  FALL: "10月",
};

// 按当前月份确定年份和季度
const now = new Date();
const currentYear = now.getFullYear();
const currentSeason = (["WINTER", "SPRING", "SUMMER", "FALL"] as const)[
  Math.floor(now.getMonth() / 3)
];
// 1 月季度时年度最佳取上一年
const yearlyBestYear = currentSeason === "WINTER" ? currentYear - 1 : currentYear;
const seasonName = `${currentYear}年${SEASON_NAME_MAP[currentSeason]}`;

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
  { key: "seasonBest", title: `${seasonName}最佳`, animeList: data.value?.seasonBest.content },
  {
    key: "seasonPopular",
    title: `${seasonName}最热`,
    animeList: data.value?.seasonPopular.content,
  },
  {
    key: "yearlyBest",
    title: `${yearlyBestYear}年度最佳`,
    animeList: data.value?.yearlyBest.content,
  },
  { key: "allTimeBest", title: "历史最佳", animeList: data.value?.allTimeBest.content },
]);

useLoad(() => {
  load();
});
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
    <AnimeListRow
      v-for="row in rows"
      :key="row.key"
      :title="row.title"
      :anime-list="row.animeList"
      :loading="loading"
    />
  </view>
</template>
