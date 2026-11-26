<script setup lang="ts">
import { useQuery } from "@urql/vue";
import { computed } from "vue";
import { useRoute } from "vue-router";

import AnimeDetailSkeleton from "@/components/AnimeDetailSkeleton.vue";
import AnimeHero from "@/components/AnimeHero.vue";
import AnimeListRow from "@/components/AnimeListRow.vue";
import AnimePlatformCard from "@/components/AnimePlatformCard.vue";
import ErrorState from "@/components/ErrorState.vue";
import { useAnimeDetailHead } from "@/composables/useAnimeDetailHead";
import { SEASON_NAME_MAP } from "@/constants/ui-options";
import { GetAnimeDetailDocument, GetSeasonAnimeDocument } from "@/graphql/generated/graphql";
import NotFoundPage from "@/pages/NotFoundPage.vue";
import { filtersToQuery } from "@/utils/queryUtils";
import { getSeasonByStartMonth } from "@/utils/seasonUtils";

const route = useRoute();
const animeId = computed(() => String(route.params.animeId));

const { data, fetching, error, executeQuery } = useQuery({
  query: GetAnimeDetailDocument,
  variables: computed(() => ({ animeId: animeId.value })),
});

const anime = computed(() => data.value?.anime);

// 跳过缓存重新请求
const retry = () => executeQuery({ requestPolicy: "network-only" });

// 资源不存在的错误按未找到处理
const isNotFound = computed(
  () => !!error.value?.graphQLErrors.some((e) => e.extensions?.classification === "NOT_FOUND"),
);

// 开播日期所在的年份和季度
const animeSeason = computed(() => {
  const match = anime.value?.startDate?.match(/^(\d{4})-(\d{2})/);
  if (!match) return undefined;
  return getSeasonByStartMonth(Number(match[1]), Number(match[2]));
});

// 没有开播季度时暂停查询
const { data: seasonData, fetching: seasonFetching } = useQuery({
  query: GetSeasonAnimeDocument,
  variables: computed(() => ({
    year: animeSeason.value?.year ?? 0,
    season: animeSeason.value?.season ?? "WINTER",
  })),
  pause: () => !animeSeason.value,
});

// 同季度按评分取前 12 部，排除当前动画
const seasonAnimeList = computed(() =>
  seasonData.value?.animeList.content
    .filter((item) => item.animeId !== anime.value?.animeId)
    .slice(0, 12),
);

// 动态 SEO 配置
useAnimeDetailHead(anime);
</script>

<template>
  <!-- 加载态与详情内容保持相同上边距。 -->
  <div v-if="fetching" class="container-detail pt-10">
    <AnimeDetailSkeleton />
  </div>
  <ErrorState v-else-if="error && !isNotFound" :error="error" @retry="retry" />
  <NotFoundPage v-else-if="!anime" />

  <template v-else>
    <!-- 按动画 ID 重建组件。 -->
    <AnimeHero :key="anime.animeId" :anime="anime" />

    <div v-if="anime.mappings.length > 0" class="container-detail pt-10">
      <h2 class="mb-5 text-[20px] font-bold text-gray-900">各平台数据</h2>
      <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <AnimePlatformCard
          v-for="mapping in anime.mappings"
          :key="mapping.mappingId"
          :mapping="mapping"
        />
      </div>
    </div>

    <!-- 横向列表按详情页宽度对齐。 -->
    <div v-if="animeSeason" class="pt-12 [--page-max-width:var(--detail-max-width)]">
      <AnimeListRow
        :title="`更多${animeSeason.year}年${SEASON_NAME_MAP[animeSeason.season]}的动画`"
        :more-link="{ path: '/anime/list', query: filtersToQuery(animeSeason) }"
        :anime-list="seasonAnimeList"
        :fetching="seasonFetching"
      />
    </div>
  </template>
</template>
