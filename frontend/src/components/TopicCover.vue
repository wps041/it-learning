<script setup>
import MacroPad from './MacroPad.vue'

defineProps({
  topic: { type: Object, required: true },
  heading: { type: String, default: 'h2' },
  titleId: String,
})

const canTilt = window.matchMedia('(hover: hover) and (pointer: fine) and (prefers-reduced-motion: no-preference)')

function tilt(event) {
  if (!canTilt.matches || event.pointerType === 'touch') return
  const cover = event.currentTarget
  const bounds = cover.getBoundingClientRect()
  const x = 2 * (event.clientX - bounds.left) / bounds.width - 1
  const y = 2 * (event.clientY - bounds.top) / bounds.height - 1
  cover.style.setProperty('--pitch', (43 - 13 * y) + 'deg')
  cover.style.setProperty('--yaw', (-9 + 18 * x) + 'deg')
  cover.style.setProperty('--roll', (-26 + 5 * x) + 'deg')
}

function resetTilt(event) {
  for (const name of ['--pitch', '--yaw', '--roll']) event.currentTarget.style.removeProperty(name)
}
</script>

<template>
  <header class="topic-cover" @pointermove="tilt" @pointerleave="resetTilt" @pointercancel="resetTilt">
    <MacroPad />
    <div class="cover-context"><span>{{ topic.kind === 'QUESTION' ? '技术问答' : '技术文章' }}</span>{{ topic.boardName }}</div>
    <component :is="heading" :id="titleId" class="cover-title">{{ topic.title }}</component>
  </header>
</template>

<style scoped>
.topic-cover {
  position: relative; isolation: isolate; overflow: hidden; container-type: inline-size;
  background: radial-gradient(ellipse at 85% 28%, #315c50, #12392f 38%, #082b26 72%);
  padding: clamp(24px,2.65vw,40px); min-height: 218px; display: flex;
  flex-direction: column; justify-content: space-between; gap: 26px; color: #fff;
}
.cover-context, .cover-title { position: relative; }
.cover-context { display: flex; align-items: center; gap: 9px; font-size: 13px; color: #e3f4ef; }
.cover-context span { padding: 4px 8px; background: #d0ed83; color: #172b22; font-weight: 700; border-radius: 3px; }
.cover-title { width: 65%; font: 700 clamp(27px,2.4vw,39px)/1.32 var(--sans, sans-serif); overflow-wrap: anywhere; letter-spacing: -.025em; }
@container (max-width: 520px) {
  .hardware { --pad-scale: .8; }
}
@container (max-width: 375px) {
  .hardware { --pad-scale: .52; height: 95px; width: 40%; }
  .cover-title { width: 100%; margin-top: 35px; }
}
@media(max-width: 600px) {
  .topic-cover { min-height: 182px; padding: 20px; }
  .cover-title { font-size: 25px; }
}
</style>
