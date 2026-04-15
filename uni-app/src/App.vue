<template>
  <view class="app">
    <router-view />
  </view>
</template>

<script setup>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'

onLaunch(() => {
  console.log('App Launch')
  
  // 检查登录状态
  const token = uni.getStorageSync('token')
  if (token) {
    console.log('用户已登录')
  }
})

onShow(() => {
  console.log('App Show')
})

onHide(() => {
  console.log('App Hide')
})
</script>

<style>
page {
  background-color: #f9fafb;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-size: 16px;
  line-height: 1.5;
  color: #111827;
}

/* 全局样式变量 */
:root {
  --color-primary: #FF7A00;
  --color-primary-dark: #FF6A00;
  --color-primary-light: #FF9533;
  --color-success: #10B981;
  --color-warning: #F59E0B;
  --color-error: #EF4444;
  --color-text-primary: #111827;
  --color-text-secondary: #4B5563;
  --color-text-tertiary: #9CA3AF;
  --color-background: #FFFFFF;
  --color-background-alt: #F9FAFB;
}

.app {
  min-height: 100vh;
}
</style>