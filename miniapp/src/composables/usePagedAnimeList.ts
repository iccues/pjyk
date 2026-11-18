import { ref, shallowRef } from "vue";

import type { AnimeCardFragment, AnimeListFragment } from "@/graphql/generated/graphql";
import { errorMessage } from "@/graphql/request";

/**
 * 触底加载的动画列表，fetchPage 接收从 0 开始的页码
 */
export function usePagedAnimeList(fetchPage: (pageNumber: number) => Promise<AnimeListFragment>) {
  const items = shallowRef<AnimeCardFragment[]>([]);
  const total = ref(0);
  const loading = ref(true);
  const error = ref<string>();
  const finished = ref(false);
  let nextPage = 0;
  // 每次 reset 递增，丢弃之前请求的结果
  let generation = 0;

  const load = async () => {
    const current = generation;
    loading.value = true;
    error.value = undefined;
    try {
      const page = await fetchPage(nextPage);
      if (current !== generation) return;
      // 按 animeId 去重后追加
      const seen = new Set(items.value.map((anime) => anime.animeId));
      items.value = [...items.value, ...page.content.filter((anime) => !seen.has(anime.animeId))];
      total.value = page.pageInfo.totalElements;
      nextPage = page.pageInfo.number + 1;
      finished.value = nextPage >= page.pageInfo.totalPages;
    } catch (e) {
      if (current === generation) error.value = errorMessage(e);
    } finally {
      if (current === generation) loading.value = false;
    }
  };

  // 丢弃进行中的请求并清空列表
  const clear = () => {
    generation++;
    items.value = [];
    total.value = 0;
    loading.value = false;
    error.value = undefined;
    finished.value = false;
    nextPage = 0;
  };

  // 清空列表并加载第一页
  const reset = () => {
    clear();
    return load();
  };

  // 加载下一页，加载中、已到底或出错时跳过
  const loadMore = async () => {
    if (loading.value || finished.value || error.value) return;
    await load();
  };

  return { items, total, loading, error, finished, clear, reset, loadMore, retry: load };
}
