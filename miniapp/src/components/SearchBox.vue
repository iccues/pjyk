<script setup lang="ts">
const keyword = defineModel<string>({ required: true });
const focused = defineModel<boolean>("focused", { default: false });

const emit = defineEmits<{ confirm: [] }>();

const onInput = (event: Event) => {
  keyword.value = (event as CustomEvent<{ value: string }>).detail.value;
};

// 清空后保持输入状态
const clear = () => {
  keyword.value = "";
  focused.value = true;
};
</script>

<template>
  <view class="flex h-9 items-center rounded-lg bg-gray-100 pl-3">
    <view class="icon-[material-symbols--search-rounded] size-4.5 shrink-0 text-gray-400" />

    <input
      :value="keyword"
      class="h-full min-w-0 flex-1 px-2 text-[30px] text-gray-900"
      type="text"
      confirm-type="search"
      placeholder="搜索动画名称"
      placeholder-style="color: #99a1af"
      :focus="focused"
      @input="onInput"
      @focus="focused = true"
      @blur="focused = false"
      @confirm="emit('confirm')"
    />

    <!-- 清空按钮 -->
    <view v-if="keyword" class="flex h-full w-9 shrink-0 items-center justify-center" @tap="clear">
      <view class="icon-[material-symbols--cancel-rounded] size-5 text-gray-400" />
    </view>
  </view>
</template>
