<script setup lang="ts">
import type { AnimeItemFragment } from "@/graphql/generated/graphql";
import { openPage } from "@/utils/navigation";

import AnimeCard from "./AnimeCard.vue";
import AnimeCardSkeleton from "./AnimeCardSkeleton.vue";

const props = defineProps<{
  title: string;
  moreUrl: string;
  animeList?: AnimeItemFragment[];
  loading: boolean;
}>();

const openMore = () => {
  openPage(props.moreUrl);
};
</script>

<template>
  <view>
    <view class="px-5">
      <view class="inline-flex items-center gap-1" @tap="openMore">
        <text class="text-[34px] font-bold text-gray-900">{{ title }}</text>
        <view
          class="icon-[material-symbols--chevron-right-rounded] size-6 shrink-0 text-gray-400"
        />
      </view>
    </view>

    <view v-if="!loading && !animeList?.length" class="py-10 text-center text-[30px] text-gray-600">
      暂无数据
    </view>

    <scroll-view
      v-else
      class="w-full whitespace-nowrap"
      :scroll-x="true"
      :show-scrollbar="false"
      :enhanced="true"
    >
      <!-- 左右留白写在轨道内，滚动到两端时保留 -->
      <view class="inline-flex gap-2.5 px-5 pt-3 pb-1">
        <template v-if="loading && !animeList?.length">
          <view v-for="index in 4" :key="index" class="w-25 shrink-0">
            <AnimeCardSkeleton />
          </view>
        </template>
        <template v-else>
          <view
            v-for="anime in animeList"
            :key="anime.animeId"
            class="w-25 shrink-0 whitespace-normal"
          >
            <AnimeCard :anime="anime" />
          </view>
        </template>
      </view>
    </scroll-view>
  </view>
</template>
