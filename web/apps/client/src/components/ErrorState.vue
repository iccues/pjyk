<script setup lang="ts">
import type { CombinedError } from "@urql/vue";
import { computed } from "vue";

const props = defineProps<{
  error: CombinedError;
}>();

defineEmits<{ retry: [] }>();

// 网络错误与服务端错误显示不同图标和提示
const isNetworkError = computed(() => !!props.error.networkError);
</script>

<template>
  <div role="alert" class="flex flex-col items-center gap-3 px-(--page-gutter) py-10 text-center">
    <span
      aria-hidden="true"
      class="size-10 shrink-0 text-gray-300"
      :class="
        isNetworkError
          ? 'icon-[material-symbols--cloud-off-outline-rounded]'
          : 'icon-[material-symbols--error-outline-rounded]'
      "
    />
    <p class="m-0 text-base font-medium text-gray-800">加载失败</p>
    <p class="m-0 text-sm text-gray-500">
      {{ isNetworkError ? "无法连接到服务器，请检查网络后重试" : "服务暂时出现问题，请稍后重试" }}
    </p>
    <button
      type="button"
      class="mt-2 rounded-full bg-gray-800 px-5 py-2 text-sm font-medium text-white transition-colors hover:bg-gray-700 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600"
      @click="$emit('retry')"
    >
      重试
    </button>
  </div>
</template>
