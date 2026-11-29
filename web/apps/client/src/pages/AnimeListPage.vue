<script setup lang="ts">
import { useQuery } from "@urql/vue";

import AnimeFilter from "@/components/AnimeFilter.vue";
import AnimeList from "@/components/AnimeList.vue";
import { useAnimeListHead } from "@/composables/useAnimeListHead";
import { useAnimeListQuery } from "@/composables/useAnimeListQuery";
import { GetAnimeListDocument } from "@/graphql/generated/graphql";

const { animeListParams, createFilterLink, createPageLink } = useAnimeListQuery();

const { data, fetching, error, executeQuery } = useQuery({
  query: GetAnimeListDocument,
  variables: animeListParams,
});

// 跳过缓存重新请求
const retry = () => executeQuery({ requestPolicy: "network-only" });

// 动态 SEO 配置
useAnimeListHead(animeListParams);
</script>

<template>
  <div class="container-page pt-8">
    <!-- 筛选器 -->
    <AnimeFilter :filters="animeListParams" :filter-link="createFilterLink" />

    <AnimeList
      :animeList="data?.animeList"
      :fetching="fetching"
      :error="error"
      :page-link="createPageLink"
      @retry="retry"
    />
  </div>
</template>
