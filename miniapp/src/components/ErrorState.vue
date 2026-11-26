<script setup lang="ts">
import { computed } from "vue";

import { requestErrorKind } from "@/graphql/request";

const props = defineProps<{
  error: unknown;
}>();

const emit = defineEmits<{ retry: [] }>();

const kind = computed(() => requestErrorKind(props.error));
</script>

<template>
  <view class="flex flex-col items-center gap-3 px-5 py-20 text-center">
    <!-- 网络错误与服务端错误显示不同图标和提示 -->
    <view
      class="size-10 shrink-0 text-gray-300"
      :class="
        kind === 'network'
          ? 'icon-[material-symbols--cloud-off-outline-rounded]'
          : 'icon-[material-symbols--error-outline-rounded]'
      "
    />
    <view class="text-[32px] font-medium text-gray-800">加载失败</view>
    <view class="text-[28px] text-gray-500">
      {{
        kind === "network" ? "无法连接到服务器，请检查网络后重试" : "服务暂时出现问题，请稍后重试"
      }}
    </view>
    <view
      class="mt-2 rounded-full bg-gray-800 px-5 py-2 text-[28px] font-medium text-white"
      @tap="emit('retry')"
    >
      重试
    </view>
  </view>
</template>
