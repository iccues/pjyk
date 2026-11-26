<script setup lang="ts">
import { useQuery } from "@urql/vue";
import { computed } from "vue";
import { useRoute } from "vue-router";

import AnimeDetailSkeleton from "@/components/AnimeDetailSkeleton.vue";
import AnimeHero from "@/components/AnimeHero.vue";
import AnimeListRow from "@/components/AnimeListRow.vue";
import AnimePlatformCard from "@/components/AnimePlatformCard.vue";
import { useAnimeDetailHead } from "@/composables/useAnimeDetailHead";
import { SEASON_NAME_MAP } from "@/constants/ui-options";
import { GetAnimeDetailDocument, GetSeasonAnimeDocument } from "@/graphql/generated/graphql";
import { filtersToQuery } from "@/utils/queryUtils";
import { getSeasonByStartMonth } from "@/utils/seasonUtils";

const route = useRoute();
const animeId = computed(() => Number(route.params.animeId));

const { data, fetching, error } = useQuery({
  query: GetAnimeDetailDocument,
  variables: computed(() => ({ animeId: animeId.value })),
});

const anime = computed(() => data.value?.anime);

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
  <div v-else-if="error" class="container-detail py-20 text-center text-red-500">
    {{ error.message }}
  </div>
  <div v-else-if="!anime" class="container-detail py-20 text-center text-gray-500">
    未找到该动画
  </div>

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
