<script setup lang="ts">
import { computed, ref } from "vue";

import type { AnimeItemFragment } from "@/graphql/generated/graphql";
import { openPage } from "@/utils/navigation";
import { getDisplayTitle } from "@/utils/title";

const props = defineProps<{
  anime: AnimeItemFragment;
}>();

const title = computed(() => getDisplayTitle(props.anime.title));

// 封面是否加载失败
const coverFailed = ref(false);

const openDetail = () => {
  openPage(`/pages/anime/index?animeId=${props.anime.animeId}`);
};
</script>

<template>
  <view class="w-full" @tap="openDetail">
    <!-- 用 padding 撑出 1:1.4 的封面比例 -->
    <view
      class="relative h-0 w-full overflow-hidden rounded-xl bg-gray-100 pt-[140%] shadow-[0_0_0_2px_rgba(16,24,40,0.1)]"
    >
      <!-- 封面缺失或加载失败时显示占位 -->
      <image
        v-if="anime.coverImage && !coverFailed"
        class="absolute inset-0 h-full w-full"
        :src="anime.coverImage"
        mode="aspectFill"
        :lazy-load="true"
        @error="coverFailed = true"
      />
      <view
        v-else
        class="absolute inset-0 flex items-center justify-center bg-gray-200 text-[26px] text-gray-400"
      >
        暂无封面
      </view>

      <template v-if="anime.averageScore">
        <view
          class="absolute inset-x-0 bottom-0 h-12 bg-[linear-gradient(to_top,rgba(0,0,0,0.7),rgba(0,0,0,0))]"
        />
        <text class="absolute right-2.5 bottom-1 text-[32px] font-bold text-white">
          {{ anime.averageScore.toFixed(0) }}
        </text>
      </template>
    </view>

    <view
      class="mt-1.5 line-clamp-2 h-[2.8em] px-0.5 text-[26px] leading-[1.4] font-medium wrap-break-word text-gray-800"
    >
      {{ title }}
    </view>
  </view>
</template>
