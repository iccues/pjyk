<script setup lang="ts">
import { computed } from "vue";

import { getPlatformConfig } from "@/constants/platforms";
import type { MappingItemFragment } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/format";

const props = defineProps<{
  mapping: MappingItemFragment;
}>();

const platformConfig = computed(() => getPlatformConfig(props.mapping.platformKey.platform));

// 按平台精度格式化原始评分
const rawScoreText = computed(() =>
  props.mapping.rawScore?.toFixed(platformConfig.value.scoreDigits ?? 1),
);
</script>

<template>
  <view
    class="flex items-center gap-3 rounded-2xl border-2 border-gray-300 bg-white px-4 py-3.5 shadow-[0_2px_8px_rgba(16,24,40,0.04)]"
  >
    <view class="min-w-0 flex-1">
      <view class="flex items-center gap-2">
        <image
          v-if="platformConfig.logo"
          class="size-5 shrink-0"
          :src="platformConfig.logo"
          mode="aspectFit"
        />
        <text class="text-[28px] font-semibold text-gray-800">{{ platformConfig.name }}</text>
      </view>

      <!-- 缺失的数据显示为横线 -->
      <view class="mt-2 flex gap-5">
        <view class="shrink-0">
          <view class="text-[22px] text-gray-400">原始评分</view>
          <view class="flex items-baseline text-[26px] font-semibold text-gray-700 tabular-nums">
            <text>{{ rawScoreText ?? "—" }}</text>
            <text
              v-if="rawScoreText && platformConfig.scoreMax"
              class="ml-0.5 text-[22px] font-medium text-gray-400"
            >
              /{{ platformConfig.scoreMax }}
            </text>
          </view>
        </view>
        <view class="shrink-0">
          <view class="text-[22px] text-gray-400">原始人气</view>
          <view class="text-[26px] font-semibold text-gray-700 tabular-nums">
            {{ mapping.rawPopularity != null ? formatInteger(mapping.rawPopularity) : "—" }}
          </view>
        </view>
        <view class="shrink-0">
          <view class="text-[22px] text-gray-400">标准化人气</view>
          <view class="text-[26px] font-semibold text-gray-700 tabular-nums">
            {{
              mapping.normalizedPopularity != null
                ? formatInteger(mapping.normalizedPopularity)
                : "—"
            }}
          </view>
        </view>
      </view>
    </view>

    <view
      v-if="mapping.normalizedScore != null"
      class="font-number shrink-0 text-[48px] leading-none font-bold text-indigo-600 tabular-nums"
    >
      {{ mapping.normalizedScore.toFixed(1) }}
    </view>
    <view v-else class="shrink-0 text-[28px] text-gray-400">—</view>
  </view>
</template>
