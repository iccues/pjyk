<script setup lang="ts">
import { computed } from "vue";

import { getPlatformConfig } from "@/constants/platforms";
import type { MappingItemFragment } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/format";

const props = defineProps<{
  mapping: MappingItemFragment;
}>();

const platformConfig = computed(() => getPlatformConfig(props.mapping.platformKey.platform));

// 缺失的数据显示为横线
const stats = computed(() => {
  const { rawScore, rawPopularity, normalizedPopularity } = props.mapping;
  return [
    { label: "原始评分", value: rawScore != null ? rawScore.toFixed(1) : "—" },
    { label: "原始人气", value: rawPopularity != null ? formatInteger(rawPopularity) : "—" },
    {
      label: "标准化人气",
      value: normalizedPopularity != null ? formatInteger(normalizedPopularity) : "—",
    },
  ];
});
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

      <view class="mt-2 flex gap-5">
        <view v-for="stat in stats" :key="stat.label" class="shrink-0">
          <view class="text-[22px] text-gray-400">{{ stat.label }}</view>
          <view class="text-[26px] font-semibold text-gray-700 tabular-nums">
            {{ stat.value }}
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
