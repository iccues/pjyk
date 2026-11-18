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
    <!-- 放大镜图标 -->
    <view class="relative size-4 shrink-0">
      <view class="absolute top-0 left-0 size-3 rounded-full border-[3px] border-gray-400" />
      <view
        class="absolute top-[23px] left-2.25 h-[3px] w-1.75 transform-[rotate(45deg)] rounded-full bg-gray-400"
      />
    </view>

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

    <!-- 清空按钮：灰色圆底加白色叉 -->
    <view v-if="keyword" class="flex h-full w-9 shrink-0 items-center justify-center" @tap="clear">
      <view class="relative size-4 rounded-full bg-gray-400">
        <view
          class="absolute top-1/2 left-1/2 h-[3px] w-2 transform-[translate(-50%,-50%)_rotate(45deg)] rounded-full bg-white"
        />
        <view
          class="absolute top-1/2 left-1/2 h-[3px] w-2 transform-[translate(-50%,-50%)_rotate(-45deg)] rounded-full bg-white"
        />
      </view>
    </view>
  </view>
</template>
