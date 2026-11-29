<script setup lang="ts">
import type { ListLayout } from "@/constants/filters";
import type { AnimeItemFragment, SortBy } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/format";

import AnimeCard from "./AnimeCard.vue";
import AnimeCardSkeleton from "./AnimeCardSkeleton.vue";
import AnimeListItem from "./AnimeListItem.vue";
import AnimeListItemSkeleton from "./AnimeListItemSkeleton.vue";
import ErrorState from "./ErrorState.vue";

withDefaults(
  defineProps<{
    items: AnimeItemFragment[];
    total: number;
    loading: boolean;
    finished: boolean;
    error?: unknown;
    emptyText?: string;
    layout?: ListLayout;
    sortBy?: SortBy;
  }>(),
  { emptyText: "暂无数据", layout: "grid", sortBy: "SCORE" },
);

const emit = defineEmits<{ retry: [] }>();
</script>

<template>
  <ErrorState v-if="error && items.length === 0" :error="error" @retry="emit('retry')" />

  <template v-else-if="loading && items.length === 0">
    <view v-if="layout === 'grid'" class="grid grid-cols-3 gap-x-2.5 gap-y-4">
      <AnimeCardSkeleton v-for="index in 9" :key="index" />
    </view>
    <view v-else>
      <AnimeListItemSkeleton v-for="index in 6" :key="index" />
    </view>
  </template>

  <view v-else-if="items.length === 0" class="py-20 text-center text-[30px] text-gray-600">
    {{ emptyText }}
  </view>

  <template v-else>
    <view v-if="layout === 'grid'" class="grid grid-cols-3 gap-x-2.5 gap-y-4">
      <AnimeCard v-for="anime in items" :key="anime.animeId" :anime="anime" />
    </view>
    <view v-else>
      <AnimeListItem
        v-for="(anime, index) in items"
        :key="anime.animeId"
        :anime="anime"
        :rank="index + 1"
        :sort-by="sortBy"
      />
    </view>

    <view v-if="error" class="pt-8 text-center text-[26px] text-red-600" @tap="emit('retry')">
      加载失败，点击重试
    </view>
    <view v-else class="pt-8 text-center text-[26px] text-gray-400">
      {{ finished ? `共 ${formatInteger(total)} 部` : "加载中…" }}
    </view>
  </template>
</template>
