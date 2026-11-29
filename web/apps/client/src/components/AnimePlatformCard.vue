<script setup lang="ts">
import { getPlatformConfig } from "@pjyk-web/shared/config/platforms.ts";
import { computed } from "vue";

import type { MappingItemFragment } from "@/graphql/generated/graphql";
import { formatInteger } from "@/utils/formatUtils";

const props = defineProps<{
  mapping: MappingItemFragment;
}>();

const platformConfig = computed(() => getPlatformConfig(props.mapping.platformKey.platform));
const animeUrl = computed(() =>
  platformConfig.value.getAnimeUrl?.(props.mapping.platformKey.platformId),
);

// 按平台精度格式化原始评分
const rawScoreText = computed(() =>
  props.mapping.rawScore?.toFixed(platformConfig.value.scoreDigits ?? 1),
);

// 有平台链接时作为外链的属性
const linkAttrs = computed(() =>
  animeUrl.value ? { href: animeUrl.value, target: "_blank", rel: "noopener noreferrer" } : {},
);
</script>

<template>
  <!-- 有平台链接时渲染为外链，否则渲染为普通卡片。 -->
  <component
    :is="animeUrl ? 'a' : 'div'"
    v-bind="linkAttrs"
    class="flex flex-col gap-3 rounded-2xl border border-gray-100 bg-gray-50/50 p-5 no-underline transition-colors"
    :class="{ 'group hover:bg-gray-100': animeUrl }"
  >
    <div class="flex items-center gap-3">
      <img
        v-if="platformConfig.logo"
        :src="platformConfig.logo"
        alt=""
        class="size-6 object-contain"
      />
      <span
        class="text-[15px] font-semibold text-gray-800 transition-colors group-hover:text-indigo-600"
      >
        {{ platformConfig.name }}
      </span>
      <span
        v-if="animeUrl"
        aria-hidden="true"
        class="icon-[material-symbols--arrow-outward-rounded] ml-auto size-4.5 shrink-0 text-gray-400 transition-colors group-hover:text-gray-600"
      />
    </div>

    <!-- 标准化评分 -->
    <div v-if="mapping.normalizedScore != null" class="flex items-baseline gap-2">
      <span class="text-[22px] leading-none font-bold text-indigo-600 tabular-nums">
        {{ mapping.normalizedScore.toFixed(1) }}
      </span>
      <span class="text-[13px] text-gray-500">标准化评分</span>
    </div>

    <!-- 补充评分与人气数据；无内容时隐藏。 -->
    <dl class="flex flex-wrap gap-x-6 gap-y-2 empty:hidden">
      <div v-if="mapping.rawScore != null" class="flex flex-col gap-0.5">
        <dt class="text-[12px] text-gray-500">原始评分</dt>
        <dd
          class="flex items-baseline gap-0.5 text-[14px] font-semibold text-indigo-600 tabular-nums"
        >
          {{ rawScoreText }}
          <span v-if="platformConfig.scoreMax" class="text-[12px] font-medium text-gray-400">
            /{{ platformConfig.scoreMax }}
          </span>
        </dd>
      </div>
      <div v-if="mapping.rawPopularity != null" class="flex flex-col gap-0.5">
        <dt class="text-[12px] text-gray-500">原始人气</dt>
        <dd class="text-[14px] font-semibold text-pink-500 tabular-nums">
          {{ formatInteger(mapping.rawPopularity) }}
        </dd>
      </div>
      <div v-if="mapping.normalizedPopularity != null" class="flex flex-col gap-0.5">
        <dt class="text-[12px] text-gray-500">标准化人气</dt>
        <dd class="text-[14px] font-semibold text-pink-500 tabular-nums">
          {{ formatInteger(mapping.normalizedPopularity) }}
        </dd>
      </div>
    </dl>
  </component>
</template>
