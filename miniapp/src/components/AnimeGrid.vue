<script setup lang="ts">
import type { AnimeCardFragment } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/format";

import AnimeCard from "./AnimeCard.vue";
import AnimeCardSkeleton from "./AnimeCardSkeleton.vue";

withDefaults(
  defineProps<{
    items: AnimeCardFragment[];
    total: number;
    loading: boolean;
    finished: boolean;
    error?: string;
    emptyText?: string;
  }>(),
  { emptyText: "暂无数据" },
);

const emit = defineEmits<{ retry: [] }>();
</script>

<template>
  <view
    v-if="error && items.length === 0"
    class="py-20 text-center text-[30px] text-red-600"
    @tap="emit('retry')"
  >
    {{ error }}，点击重试
  </view>

  <view v-else-if="loading && items.length === 0" class="grid grid-cols-3 gap-x-2.5 gap-y-4">
    <AnimeCardSkeleton v-for="index in 9" :key="index" />
  </view>

  <view v-else-if="items.length === 0" class="py-20 text-center text-[30px] text-gray-600">
    {{ emptyText }}
  </view>

  <template v-else>
    <view class="grid grid-cols-3 gap-x-2.5 gap-y-4">
      <AnimeCard v-for="anime in items" :key="anime.animeId" :anime="anime" />
    </view>

    <view v-if="error" class="pt-8 text-center text-[26px] text-red-600" @tap="emit('retry')">
      加载失败，点击重试
    </view>
    <view v-else class="pt-8 text-center text-[26px] text-gray-400">
      {{ finished ? `共 ${formatInteger(total)} 部` : "加载中…" }}
    </view>
  </template>
</template>
