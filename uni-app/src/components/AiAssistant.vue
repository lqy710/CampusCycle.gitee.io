<template>
  <view class="ai-assistant" v-if="isLoggedIn">
    <view
      class="float-btn"
      :style="{ left: posX + 'px', top: posY + 'px' }"
      @touchstart="onTouchStart"
      @touchmove.stop.prevent="onTouchMove"
      @touchend="onTouchEnd"
      @mousedown="onMouseDown"
      @click="openChat"
    >
      <view class="float-btn-inner">
        <text class="float-icon">🤖</text>
      </view>
      <view v-if="showPulse" class="pulse-ring"></view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow, onUnload } from '@dcloudio/uni-app'

const isLoggedIn = ref(false)
const posX = ref(0)
const posY = ref(0)
const showPulse = ref(true)

let startX = 0
let startY = 0
let startPosX = 0
let startPosY = 0
let hasMoved = false
let windowWidth = 375
let windowHeight = 667
let isDragging = false

const checkLoginStatus = () => {
  const token = uni.getStorageSync('token')
  isLoggedIn.value = !!token
}

const initPosition = () => {
  const sysInfo = uni.getSystemInfoSync()
  windowWidth = sysInfo.windowWidth
  windowHeight = sysInfo.windowHeight
  posX.value = windowWidth - 56 - 16
  posY.value = windowHeight * 0.65
}

onMounted(() => {
  initPosition()
  checkLoginStatus()

  setTimeout(() => {
    showPulse.value = false
  }, 3000)
})

onShow(() => {
  checkLoginStatus()
})

const onTouchStart = (e) => {
  const touch = e.touches[0]
  startX = touch.clientX
  startY = touch.clientY
  startPosX = posX.value
  startPosY = posY.value
  hasMoved = false
}

const onTouchMove = (e) => {
  const touch = e.touches[0]
  const dx = touch.clientX - startX
  const dy = touch.clientY - startY

  if (Math.abs(dx) > 5 || Math.abs(dy) > 5) {
    hasMoved = true
  }

  let newX = startPosX + dx
  let newY = startPosY + dy

  const btnSize = 56
  newX = Math.max(0, Math.min(newX, windowWidth - btnSize))
  newY = Math.max(0, Math.min(newY, windowHeight - btnSize))

  posX.value = newX
  posY.value = newY
}

const onTouchEnd = () => {
  snapToEdge()
}

const onMouseDown = (e) => {
  // H5 鼠标拖拽支持
  startX = e.clientX
  startY = e.clientY
  startPosX = posX.value
  startPosY = posY.value
  hasMoved = false
  isDragging = true

  const onMouseMove = (moveEvent) => {
    if (!isDragging) return
    const dx = moveEvent.clientX - startX
    const dy = moveEvent.clientY - startY

    if (Math.abs(dx) > 5 || Math.abs(dy) > 5) {
      hasMoved = true
    }

    let newX = startPosX + dx
    let newY = startPosY + dy

    const btnSize = 56
    newX = Math.max(0, Math.min(newX, windowWidth - btnSize))
    newY = Math.max(0, Math.min(newY, windowHeight - btnSize))

    posX.value = newX
    posY.value = newY
  }

  const onMouseUp = () => {
    isDragging = false
    snapToEdge()
    document.removeEventListener('mousemove', onMouseMove)
    document.removeEventListener('mouseup', onMouseUp)
  }

  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
}

const snapToEdge = () => {
  const centerX = windowWidth / 2
  const btnSize = 56
  if (posX.value + btnSize / 2 < centerX) {
    posX.value = 16
  } else {
    posX.value = windowWidth - btnSize - 16
  }
}

const openChat = () => {
  if (hasMoved) return
  uni.navigateTo({ url: '/pages/ai-chat/index' })
}

onUnload(() => {})
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  z-index: 9999;
  pointer-events: none;
  top: 0;
  left: 0;
  width: 0;
  height: 0;
}

.float-btn {
  position: fixed;
  width: 112rpx;
  height: 112rpx;
  pointer-events: auto;
  z-index: 9999;
}

.float-btn-inner {
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 32rpx rgba(255, 122, 0, 0.4);
  position: relative;
  z-index: 2;
}

.float-btn-inner:active {
  transform: scale(0.92);
}

.float-icon {
  font-size: 48rpx;
}

.pulse-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  border: 4rpx solid #FF7A00;
  transform: translate(-50%, -50%);
  animation: pulseRing 2s ease-out infinite;
  z-index: 1;
}

@keyframes pulseRing {
  0% {
    width: 112rpx;
    height: 112rpx;
    opacity: 0.8;
  }
  100% {
    width: 200rpx;
    height: 200rpx;
    opacity: 0;
  }
}
</style>
