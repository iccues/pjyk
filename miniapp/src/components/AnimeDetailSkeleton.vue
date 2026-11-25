<template>
  <view class="animate-pulse">
    <view class="flex gap-4 px-5 pt-5">
      <view class="w-28 shrink-0">
        <view class="h-0 w-full rounded-xl bg-gray-200 pt-[140%]" />
      </view>
      <view class="flex min-w-0 flex-1 flex-col gap-2.5 pt-1">
        <view class="h-6 rounded-full bg-gray-200" />
        <view class="h-3.5 w-3/4 rounded-full bg-gray-200" />
        <view class="h-3.5 w-1/2 rounded-full bg-gray-200" />
      </view>
    </view>

    <view class="mt-6 flex gap-8 px-5">
      <view class="h-12 w-24 rounded-xl bg-gray-200" />
      <view class="h-12 w-28 rounded-xl bg-gray-200" />
    </view>

    <view class="mt-7 px-5">
      <view class="h-5 w-28 rounded-full bg-gray-200" />
      <view class="mt-3 flex flex-col gap-3 px-1.5">
        <view v-for="index in 3" :key="index" class="h-22.5 rounded-2xl bg-gray-200" />
      </view>
    </view>
  </view>
</template>
