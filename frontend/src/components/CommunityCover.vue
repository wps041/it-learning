<script setup>
import { onMounted, onBeforeUnmount } from 'vue'
import Lenis from 'lenis'
import 'lenis/dist/lenis.css'
import { PenLine } from 'lucide-vue-next'
import AppAction from './AppAction.vue'
import communityArt from '../assets/community-press.webp'

defineProps({
  boardCount: { type: Number, required: true },
  postCount: { type: Number, required: true },
})
defineEmits(['publish'])

const canTilt = window.matchMedia('(hover: hover) and (pointer: fine) and (prefers-reduced-motion: no-preference)')

const motionPreference = window.matchMedia('(prefers-reduced-motion: reduce)')
let scroller
function syncScroll() {
  scroller?.destroy()
  scroller = motionPreference.matches ? undefined : new Lenis({
    autoRaf: true,
    autoToggle: true,
    naiveDimensions: true,
    lerp: .115,
    syncTouch: false,
    prevent: node => node.tagName === 'DIALOG',
  })
}
onMounted(() => {
  syncScroll()
  motionPreference.addEventListener('change', syncScroll)
})
onBeforeUnmount(() => {
  motionPreference.removeEventListener('change', syncScroll)
  scroller?.destroy()
})

function tilt(event) {
  if (!canTilt.matches || event.pointerType === 'touch') return
  const cover = event.currentTarget
  const rect = cover.getBoundingClientRect()
  const x = 2 * (event.clientX - rect.left) / rect.width - 1
  const y = 2 * (event.clientY - rect.top) / rect.height - 1
  cover.style.setProperty('--art-pose',
    `perspective(650px) translate(${x * 9}px, ${y * 3}px) rotateX(${-y * 6}deg) rotateY(${x * 10}deg)`)
}

function resetTilt(event) {
  event.currentTarget.style.removeProperty('--art-pose')
}
</script>

<template>
  <header class="community-cover" @pointermove="tilt" @pointerleave="resetTilt" @pointercancel="resetTilt">
    <div class="cover-copy">
      <h1 id="feed-title" tabindex="-1">学习社区</h1>
      <p v-if="boardCount"><span>{{ boardCount }}</span> 个技术版块<i aria-hidden="true">/</i><span>{{ postCount }}</span> 篇文章与问答</p>
      <AppAction class="primary" @click="$emit('publish')"><PenLine :size="16" /> 发布内容</AppAction>
    </div>
    <div class="cover-art" aria-hidden="true">
      <div class="computer-print">
        <img :src="communityArt" alt="" width="960" height="640" />
        <span class="crt-screen"></span>
      </div>
    </div>
  </header>
</template>
