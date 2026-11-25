<script setup lang="ts">
import Taro, {
  useDidHide,
  useDidShow,
  useLoad,
  useReachBottom,
  useShareAppMessage,
} from "@tarojs/taro";
import { ref, watch } from "vue";

import AnimeList from "@/components/AnimeList.vue";
import SearchBox from "@/components/SearchBox.vue";
import { usePagedAnimeList } from "@/composables/usePagedAnimeList";
import { GetAnimeListBySearchDocument } from "@/graphql/generated/graphql";
import { request } from "@/graphql/request";
import { formatInteger } from "@/utils/format";

const PAGE_SIZE = 30;

// 停止输入后发起搜索的延迟
const SEARCH_DELAY = 300;

// input 是输入框内容，keyword 是已发起搜索的关键词
const input = ref("");
const keyword = ref("");
const focused = ref(false);

const { items, total, loading, error, finished, clear, reset, loadMore, retry } = usePagedAnimeList(
  async (pageNumber) => {
    const data = await request(GetAnimeListBySearchDocument, {
      keyword: keyword.value,
      pageNumber,
      pageSize: PAGE_SIZE,
    });
    return data.animeListBySearch;
  },
);

const search = (value: string) => {
  if (value === keyword.value) return;
  keyword.value = value;
  void Taro.pageScrollTo({ scrollTop: 0, duration: 0 });
  if (value) {
    void reset();
  } else {
    clear();
  }
};

let timer: ReturnType<typeof setTimeout> | undefined;

// 清空时立即清除结果，输入时停顿后再搜索
watch(input, (value) => {
  clearTimeout(timer);
  const trimmed = value.trim();
  if (trimmed) {
    timer = setTimeout(() => search(trimmed), SEARCH_DELAY);
  } else {
    search("");
  }
});

// 点键盘上的搜索：立即搜索并收起键盘
const searchNow = () => {
  clearTimeout(timer);
  search(input.value.trim());
  focused.value = false;
};

// 从分享卡片进入时带有关键词
useLoad((options: { keyword?: string }) => {
  const value = (options.keyword ?? "").trim();
  if (!value) return;
  input.value = value;
  search(value);
});

// 切到本页且没有关键词时弹出键盘
useDidShow(() => {
  if (!keyword.value) focused.value = true;
});

useDidHide(() => {
  focused.value = false;
});

useReachBottom(() => {
  if (keyword.value) void loadMore();
});

useShareAppMessage(() => ({
  title: keyword.value ? `${keyword.value} - 搜索结果 - 有希计划` : "有希计划 - 动画综合评分平台",
  path: keyword.value
    ? `/pages/search/index?keyword=${encodeURIComponent(keyword.value)}`
    : "/pages/index/index",
}));
</script>

<template>
  <!-- 固定在顶部，下方占位撑出同样高度 -->
  <view
    class="fixed inset-x-0 top-0 z-10 flex h-13 items-center border-b border-gray-200 bg-white px-5"
  >
    <SearchBox v-model="input" v-model:focused="focused" class="flex-1" @confirm="searchNow" />
  </view>
  <view class="h-13" />

  <view v-if="!keyword" class="px-5 py-20 text-center text-[30px] text-gray-500">
    输入动画名称开始搜索
  </view>

  <view v-else class="px-5 pt-4 pb-8">
    <view v-if="total > 0" class="mb-3 text-[26px] text-gray-500">
      找到 {{ formatInteger(total) }} 部相关动画
    </view>
    <AnimeList
      :items="items"
      :total="total"
      :loading="loading"
      :finished="finished"
      :error="error"
      empty-text="没有找到相关动画"
      @retry="retry"
    />
  </view>
</template>
