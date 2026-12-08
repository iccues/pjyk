<script setup lang="ts">
import { Filter } from "@element-plus/icons-vue";
import { ElDatePicker, ElIcon, ElOption, ElSelect } from "element-plus";

import {
  MISSING_PLATFORM_OPTIONS,
  REVIEW_STATUS_OPTIONS,
  SEASON_OPTIONS,
} from "@/constants/ui-options";
import type { ReviewStatus, Season } from "@/types/adminAnime";

const selectedReviewStatus = defineModel<ReviewStatus | "">("selectedReviewStatus", {
  required: true,
});
const selectedYear = defineModel<number | null>("selectedYear", { required: true });
const selectedSeason = defineModel<Season | "">("selectedSeason", { required: true });
const selectedMissingPlatform = defineModel<string>("selectedMissingPlatform", {
  required: true,
});
</script>

<template>
  <div class="mb-3 flex flex-wrap items-center gap-2">
    <el-icon><Filter /></el-icon>
    <span class="text-sm text-gray-600">筛选：</span>

    <el-select
      v-model="selectedReviewStatus"
      placeholder="审核状态"
      size="small"
      style="width: 110px"
    >
      <el-option
        v-for="option in REVIEW_STATUS_OPTIONS"
        :key="option.label"
        :label="option.label"
        :value="option.value"
      />
    </el-select>

    <el-date-picker
      v-model="selectedYear"
      type="year"
      placeholder="年份"
      size="small"
      style="width: 100px"
      value-format="YYYY"
      clearable
    />

    <el-select v-model="selectedSeason" placeholder="季度" size="small" style="width: 100px">
      <el-option
        v-for="option in SEASON_OPTIONS"
        :key="option.label"
        :label="option.label"
        :value="option.value"
      />
    </el-select>

    <el-select
      v-model="selectedMissingPlatform"
      placeholder="缺少平台"
      size="small"
      style="width: 130px"
    >
      <el-option
        v-for="option in MISSING_PLATFORM_OPTIONS"
        :key="option.label"
        :label="option.label"
        :value="option.value"
      />
    </el-select>
  </div>
</template>
