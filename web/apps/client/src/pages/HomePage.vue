<script setup lang="ts">
import { useQuery } from "@urql/vue";
import type { RouteLocationRaw } from "vue-router";

import AnimeListRow from "@/components/AnimeListRow.vue";
import ErrorState from "@/components/ErrorState.vue";
import HomeHero from "@/components/HomeHero.vue";
import { SEASON_NAME_MAP } from "@/constants/ui-options";
import {
  GetHomeAnimeRowsDocument,
  type GetAnimeListQueryVariables,
} from "@/graphql/generated/graphql";
import { filtersToQuery } from "@/utils/queryUtils";
import { getSeasonByMonth } from "@/utils/seasonUtils";

// 当前年份和季度
const now = new Date();
const currentYear = now.getFullYear();
const currentSeason = getSeasonByMonth(now.getMonth() + 1);
const yearlyBestYear = currentSeason === "WINTER" ? currentYear - 1 : currentYear;

const createAnimeListLink = (filters: GetAnimeListQueryVariables = {}): RouteLocationRaw => ({
  path: "/anime/list",
  query: filtersToQuery(filters),
});

const seasonBestLink = createAnimeListLink({ year: currentYear, season: currentSeason });
const seasonPopularLink = createAnimeListLink({
  year: currentYear,
  season: currentSeason,
  sortBy: "POPULARITY",
});
const yearlyBestLink = createAnimeListLink({ year: yearlyBestYear });
const allTimeBestLink = createAnimeListLink();

const { data, fetching, error, executeQuery } = useQuery({
  query: GetHomeAnimeRowsDocument,
  variables: {
    currentYear,
    currentSeason,
    yearlyBestYear,
  },
});

// 跳过缓存重新请求
const retry = () => executeQuery({ requestPolicy: "network-only" });
</script>

<template>
  <HomeHero />

  <div class="space-y-16 pt-6">
    <!-- 重试时显示各行骨架屏。 -->
    <ErrorState v-if="error && !fetching" :error="error" @retry="retry" />

    <template v-else>
      <!-- 本季最佳 -->
      <AnimeListRow
        :title="`${currentYear}年${SEASON_NAME_MAP[currentSeason]}最佳`"
        :more-link="seasonBestLink"
        :animeList="data?.seasonBest.content"
        :fetching="fetching"
      />
      <!-- 当季最高热度 -->
      <AnimeListRow
        :title="`${currentYear}年${SEASON_NAME_MAP[currentSeason]}最热`"
        :more-link="seasonPopularLink"
        :animeList="data?.seasonPopular.content"
        :fetching="fetching"
      />
      <!-- 年度最佳 -->
      <AnimeListRow
        :title="`${yearlyBestYear}年度最佳`"
        :more-link="yearlyBestLink"
        :animeList="data?.yearlyBest.content"
        :fetching="fetching"
      />
      <!-- 历史最佳 -->
      <AnimeListRow
        title="历史最佳"
        :more-link="allTimeBestLink"
        :animeList="data?.allTimeBest.content"
        :fetching="fetching"
      />
    </template>
  </div>
</template>
