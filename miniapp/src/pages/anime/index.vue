<script setup lang="ts">
import Taro, { useLoad, useShareAppMessage } from "@tarojs/taro";
import { computed, ref, shallowRef } from "vue";

import AnimeDetailSkeleton from "@/components/AnimeDetailSkeleton.vue";
import AnimeShelf from "@/components/AnimeShelf.vue";
import PlatformScoreCard from "@/components/PlatformScoreCard.vue";
import {
  GetAnimeDetailDocument,
  GetSeasonAnimeDocument,
  type AnimeItemFragment,
  type GetAnimeDetailQuery,
} from "@/graphql/generated/graphql";
import { errorMessage, request } from "@/graphql/request";
import { listPageUrl } from "@/utils/filters";
import { formatInteger } from "@/utils/format";
import { formatSeason, seasonOfStartMonth } from "@/utils/season";

const animeId = ref("");
// 请求返回前为 undefined，未找到时为 null
const anime = shallowRef<GetAnimeDetailQuery["anime"]>();
const error = ref<string>();

const displayTitle = computed(() => {
  const t = anime.value?.title;
  return t ? t.titleCn || t.titleNative || t.titleRomaji || t.titleEn || "" : "";
});

// 去掉与主标题重复的名称
const subTitles = computed(() => {
  const t = anime.value?.title;
  if (!t) return [];
  const candidates = [t.titleCn ? t.titleNative : null, t.titleRomaji, t.titleEn];
  const titles = candidates.filter(
    (title): title is string => !!title && title !== displayTitle.value,
  );
  return [...new Set(titles)];
});

// 开播日期所在的年份和季度
const animeSeason = computed(() => {
  const match = anime.value?.startDate?.match(/^(\d{4})-(\d{2})/);
  if (!match) return undefined;
  return seasonOfStartMonth(Number(match[1]), Number(match[2]));
});

const seasonAnimeList = shallowRef<AnimeItemFragment[]>();
const seasonLoading = ref(true);

// 同季度按评分取前 12 部，排除当前动画
const loadSeasonAnime = async () => {
  if (!animeSeason.value) return;
  seasonLoading.value = true;
  try {
    const data = await request(GetSeasonAnimeDocument, animeSeason.value);
    seasonAnimeList.value = data.animeList.content
      .filter((item) => String(item.animeId) !== animeId.value)
      .slice(0, 12);
  } catch {
    seasonAnimeList.value = [];
  } finally {
    seasonLoading.value = false;
  }
};

const load = async () => {
  error.value = undefined;
  try {
    const data = await request(GetAnimeDetailDocument, { animeId: Number(animeId.value) });
    anime.value = data.anime;
    if (displayTitle.value) void Taro.setNavigationBarTitle({ title: displayTitle.value });
  } catch (e) {
    error.value = errorMessage(e);
    return;
  }
  void loadSeasonAnime();
};

const previewCover = () => {
  if (anime.value?.coverImage) void Taro.previewImage({ urls: [anime.value.coverImage] });
};

useLoad((options: { animeId?: string }) => {
  animeId.value = options.animeId ?? "";
  // 非数字 id 直接显示未找到
  if (/^\d+$/.test(animeId.value)) {
    load();
  } else {
    anime.value = null;
  }
});

useShareAppMessage(() => ({
  title: displayTitle.value ? `${displayTitle.value} - 有希计划` : "有希计划",
  path: `/pages/anime/index?animeId=${animeId.value}`,
}));
</script>

<template>
  <view v-if="anime === null" class="px-5 pt-20 text-center text-[30px] text-gray-500">
    未找到该动画
  </view>

  <view
    v-else-if="error && !anime"
    class="px-5 pt-20 text-center text-[30px] text-red-600"
    @tap="load"
  >
    {{ error }}，点击重试
  </view>

  <AnimeDetailSkeleton v-else-if="!anime" />

  <view v-else class="pb-10">
    <view class="flex gap-4 px-5 pt-5">
      <view class="w-28 shrink-0">
        <!-- 用 padding 撑出 1:1.4 的封面比例 -->
        <view
          class="relative h-0 w-full overflow-hidden rounded-xl bg-gray-100 pt-[140%] shadow-[0_0_0_2px_rgba(16,24,40,0.1)]"
          @tap="previewCover"
        >
          <image
            v-if="anime.coverImage"
            class="absolute inset-0 h-full w-full"
            :src="anime.coverImage"
            mode="aspectFill"
          />
        </view>
      </view>

      <view class="min-w-0 flex-1 pt-1">
        <view class="text-[40px] leading-snug font-bold wrap-break-word text-gray-900">
          {{ displayTitle }}
        </view>
        <view
          v-for="(subTitle, index) in subTitles"
          :key="index"
          class="mt-1.5 truncate text-[26px] text-gray-500"
        >
          {{ subTitle }}
        </view>
        <view v-if="anime.startDate" class="mt-2.5 text-[24px] text-gray-400">
          {{ anime.startDate }} 开播
        </view>
      </view>
    </view>

    <view class="mt-6 flex gap-8 px-5">
      <view>
        <view class="text-[24px] font-bold text-gray-500">综合评分</view>
        <view v-if="anime.averageScore != null" class="mt-1 flex items-baseline">
          <text
            class="font-number text-[64px] leading-none font-black text-indigo-600 tabular-nums"
          >
            {{ anime.averageScore.toFixed(1) }}
          </text>
          <text class="ml-1 text-[32px] font-medium text-gray-400">/100</text>
        </view>
        <view v-else class="mt-2 text-[30px] text-gray-400">—</view>
      </view>

      <view>
        <view class="text-[24px] font-bold text-gray-500">人气值</view>
        <view
          v-if="anime.popularity != null"
          class="font-number mt-1 text-[64px] leading-none font-black text-pink-500 tabular-nums"
        >
          {{ formatInteger(anime.popularity) }}
        </view>
        <view v-else class="mt-2 text-[30px] text-gray-400">—</view>
      </view>
    </view>

    <view v-if="anime.mappings.length > 0" class="mt-7 px-5">
      <view class="text-[34px] font-bold text-gray-900">各平台数据</view>
      <view class="mt-3 flex flex-col gap-3 px-1.5">
        <PlatformScoreCard
          v-for="mapping in anime.mappings"
          :key="mapping.mappingId"
          :mapping="mapping"
        />
      </view>
    </view>

    <view v-if="animeSeason" class="mt-8">
      <AnimeShelf
        :title="`更多${formatSeason(animeSeason.year, animeSeason.season)}的动画`"
        :more-url="listPageUrl(animeSeason)"
        :anime-list="seasonAnimeList"
        :loading="seasonLoading"
      />
    </view>
  </view>
</template>
