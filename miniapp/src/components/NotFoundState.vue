<script setup lang="ts">
import Taro from "@tarojs/taro";

const goHome = () => {
  void Taro.switchTab({ url: "/pages/index/index" });
};

// 没有上一页时回到首页
const goBack = () => {
  if (Taro.getCurrentPages().length > 1) {
    void Taro.navigateBack();
  } else {
    goHome();
  }
};
</script>

<template>
  <view class="flex flex-col items-center gap-6 px-5 pt-20 text-center">
    <view class="font-number text-[192px] leading-none font-bold text-gray-200">404</view>

    <view class="text-[48px] font-semibold text-gray-800">页面不存在</view>

    <view class="text-[28px] leading-relaxed text-gray-500">
      你访问的页面可能已被删除、移动，或从未存在过。
    </view>

    <view class="flex justify-center gap-3 pt-2">
      <view
        class="rounded-full bg-gray-800 px-5 py-2 text-[28px] font-medium text-white"
        @tap="goHome"
      >
        返回首页
      </view>
      <view
        class="rounded-full border-2 border-gray-300 px-5 py-2 text-[28px] font-medium text-gray-600"
        @tap="goBack"
      >
        返回上一页
      </view>
    </view>
  </view>
</template>
