<template>
  <view>
    <text>{{ msg }}</text>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";

const msg = ref("Hello world");
</script>
