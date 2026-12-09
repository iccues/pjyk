<script setup lang="ts">
import { computed, ref } from "vue";

import type { GetAnimeDetailQuery } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/formatUtils";
import { getDisplayTitle, getSubTitles } from "@/utils/titleUtils";

const props = defineProps<{
  anime: NonNullable<GetAnimeDetailQuery["anime"]>;
}>();

const displayTitle = computed(() => getDisplayTitle(props.anime.title));
const subTitles = computed(() => getSubTitles(props.anime.title));

// 封面是否加载失败
const coverFailed = ref(false);
</script>

<template>
  <div class="container-detail flex flex-col items-center gap-8 py-10 sm:flex-row sm:items-start">
    <!-- 封面缺失或加载失败时不显示封面列。 -->
    <div v-if="anime.coverImage && !coverFailed" class="shrink-0">
      <img
        :src="anime.coverImage"
        :alt="displayTitle"
        class="w-64 rounded-2xl object-cover shadow-lg sm:w-60"
        @error="coverFailed = true"
      />
    </div>

    <!-- Info -->
    <div
      class="flex min-w-0 flex-col items-center justify-center gap-3 text-center sm:items-start sm:justify-start sm:text-left"
    >
      <!-- Main title -->
      <h1 class="m-0 text-[24px] leading-tight font-bold text-gray-900 sm:text-[30px]">
        {{ displayTitle }}
      </h1>

      <!-- Sub titles -->
      <div v-if="subTitles.length > 0" class="flex flex-col gap-1">
        <p v-for="t in subTitles" :key="t" class="m-0 text-[14px] text-gray-500">
          {{ t }}
        </p>
      </div>

      <!-- Meta tags -->
      <div
        v-if="anime.startDate"
        class="mt-2 flex flex-wrap items-center justify-center gap-2 text-[14px] text-gray-400 sm:justify-start"
      >
        <span>{{ anime.startDate }} 开播</span>
      </div>

      <!-- Stats Row -->
      <div class="mt-4 flex flex-wrap items-center justify-center gap-6 sm:justify-start">
        <div v-if="anime.averageScore" class="flex flex-col items-center sm:items-start">
          <span class="text-[12px] font-bold tracking-wider text-gray-500 uppercase">综合评分</span>
          <div class="flex items-baseline">
            <span class="text-[32px] leading-none font-black text-indigo-600">
              {{ anime.averageScore.toFixed(1) }}
            </span>
            <span class="ml-1 text-[16px] font-medium text-gray-400">/100</span>
          </div>
        </div>
        <div v-if="anime.popularity" class="flex flex-col items-center sm:items-start">
          <span class="text-[12px] font-bold tracking-wider text-gray-500 uppercase">综合热度</span>
          <span class="text-[32px] leading-none font-black text-pink-500 tabular-nums">
            {{ formatInteger(anime.popularity) }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>
