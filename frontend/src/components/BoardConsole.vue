<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { BookOpen, ChevronRight, CircuitBoard } from 'lucide-vue-next'
import { boardIcons } from '../navigation'
import Orb from './vue-bits/Orb.vue'

const props = defineProps({
  boards: { type: Array, required: true },
  activeBoard: { type: [String, Number], required: true },
})
defineEmits(['select'])

const palettes = {
  all: ['#ffb29b', '#a4acf6', '#3f3569'],
  java: ['#ffae98', '#f8957f', '#713e4b'],
  frontend: ['#97dfc6', '#69cbb2', '#245850'],
  database: ['#adbeff', '#88a6ed', '#2d3a6b'],
  tools: ['#efc481', '#dda05d', '#61492f'],
}

const desktop = window.matchMedia('(min-width: 1050px)')
const motionPreference = window.matchMedia('(prefers-reduced-motion: reduce)')
const showOrb = ref(desktop.matches)
const reducedMotion = ref(motionPreference.matches)
const current = computed(() => props.boards.find(board => board.id === props.activeBoard))
const colors = computed(() => palettes[current.value?.code] || palettes.all)
const postCount = computed(() => current.value?.postCount ?? props.boards.reduce((sum, board) => sum + board.postCount, 0))

function syncDisplay() {
  showOrb.value = desktop.matches
  reducedMotion.value = motionPreference.matches
}

onMounted(() => {
  desktop.addEventListener('change', syncDisplay)
  motionPreference.addEventListener('change', syncDisplay)
})

onBeforeUnmount(() => {
  desktop.removeEventListener('change', syncDisplay)
  motionPreference.removeEventListener('change', syncDisplay)
})
</script>

<template>
  <section class="panel board-console" :data-wide="showOrb" aria-labelledby="board-title">
    <div class="board-controls">
      <div class="console-heading">
        <h2 id="board-title"><CircuitBoard :size="18" aria-hidden="true" /> 技术版块</h2>
        <button
          class="inline-button console-reset" type="button" :aria-pressed="activeBoard === ''"
          @click="$emit('select', '')"
        >
          全部版块 <ChevronRight :size="14" aria-hidden="true" />
        </button>
      </div>
      <div class="console-keys">
        <button
          v-for="board in boards" :key="board.id" class="board-key" type="button"
          :data-board="board.code" :aria-label="board.name" :aria-pressed="activeBoard === board.id"
          @click="$emit('select', board.id)"
        >
          <span class="key-label">
            <component :is="boardIcons[board.code] || BookOpen" :size="19" aria-hidden="true" />
            <strong>{{ board.name }}</strong>
            <small>{{ board.postCount }} 篇</small>
          </span>
          <span class="key-description">{{ board.description }}</span>
        </button>
      </div>
    </div>
    <div v-if="showOrb" class="console-orbit" :data-board="current?.code">
      <div class="console-lens">
        <Orb
          class="console-orb" aria-hidden="true" :colors="colors" background-color="#150f18"
          :size="0.83" :glow="1.1" :bleed="0.82" :highlight="0.82" :trail="0.85"
          :speed="0.56" :tilt-x="11" :tilt-y="-13" :hover-intensity="0.8"
          :intro="false" :paused="reducedMotion" :dpr="1.25"
        />
        <div class="console-readout" aria-live="polite">
          <span>{{ current?.name || '全部版块' }}</span>
          <strong>{{ postCount }}<small> 篇</small></strong>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.board-console {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  align-items: center;
  gap: 22px;
  margin-block: 28px 26px;
  padding: 20px;
  border-color: #50434f;
  background:
    radial-gradient(ellipse at 13% 0%, #3b28385e, transparent 74%),
    linear-gradient(156deg, #211d25, #17141b 75%);
  box-shadow: inset 0 1px #fbceec18, 0 11px 24px #08060a5e;
}
.board-console[data-wide="true"] { grid-template-columns: minmax(0, 1fr) minmax(205px, 30%); }
.board-controls { min-width: 0; }
.console-heading { display: flex; align-items: center; justify-content: space-between; gap: 9px; margin-bottom: 13px; }
.console-heading h2 { display: flex; align-items: center; gap: 8px; font-size: 16px; }
.console-heading h2 svg { color: #e2a797; }
.console-reset {
  display: inline-flex; align-items: center; gap: 3px; padding: 4px 0;
  font-size: 12px; white-space: nowrap; text-decoration: none;
}
.console-reset[aria-pressed="true"] { color: var(--muted); }
.console-reset:hover { color: var(--accent); text-decoration: underline; }
.console-keys {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 13px 10px;
  padding: 10px 10px 16px;
  border: 1px solid #0e0b12;
  border-radius: 12px;
  background: #100e14b8;
  box-shadow: inset 0 2px 5px #0009, 0 1px #eacef01a;
}
.board-key {
  --key-tone: var(--board-tone, var(--accent));
  --key-rim: color-mix(in srgb, var(--key-tone) 36%, #302731);
  display: grid;
  grid-template-rows: auto 1fr;
  align-items: start;
  gap: 5px;
  min-height: 70px;
  min-width: 0;
  padding: 10px 11px;
  border: 1px solid var(--key-rim);
  border-radius: 8px;
  background: linear-gradient(165deg, color-mix(in srgb, var(--key-tone) 13%, #2d2730), #222028 73%);
  box-shadow: inset 0 1px #fff8ff26, inset 0 -1px #08060a8a, 0 5px #100d14, 0 6px var(--key-rim);
  text-align: left;
  transition: border-color .18s ease, box-shadow .18s ease, transform .16s cubic-bezier(.2,.8,.25,1.2);
}
.board-key:hover, .board-key[aria-pressed="true"] {
  border-color: color-mix(in srgb, var(--key-tone) 74%, var(--border));
  background: linear-gradient(165deg, color-mix(in srgb, var(--key-tone) 22%, #2d2730), #242029 73%);
}
.board-key[aria-pressed="true"] {
  transform: translateY(2px);
  box-shadow: inset 0 1px #fff8ff35, 0 3px #100d14, 0 4px var(--key-rim);
}
.board-key:active {
  transform: translateY(4px);
  box-shadow: inset 0 1px #fff8ff35, 0 1px #100d14, 0 2px var(--key-rim);
}
.key-label { display: flex; align-items: center; gap: 7px; min-width: 0; }
.key-label svg, .key-label small { color: var(--key-tone); }
.key-label strong { font-size: 14px; }
.key-label small { margin-left: auto; font: 11px var(--mono); white-space: nowrap; }
.key-description { color: var(--muted); font-size: 11px; line-height: 1.5; overflow-wrap: anywhere; }
.console-orbit {
  --console-tone: var(--board-tone, #d3b7cb);
  min-width: 0;
  display: grid;
  place-items: center;
  border-left: 1px solid #cdb1d820;
  background: radial-gradient(ellipse at center, color-mix(in srgb, var(--console-tone) 12%, transparent), transparent 69%);
}
.console-lens {
  display: grid;
  place-items: center;
  isolation: isolate;
  position: relative;
  width: min(100%, 226px);
  aspect-ratio: 1;
  border-radius: 50%;
  background: radial-gradient(circle, #16121d 19%, #16121d80 41%, transparent 62%);
}
.console-lens::before, .console-lens::after {
  content: "";
  position: absolute;
  border: 1px solid color-mix(in srgb, var(--console-tone) 43%, transparent);
  border-radius: 50%;
  pointer-events: none;
}
.console-lens::before { inset: 5%; transform: rotate(-25deg) scaleY(.49); }
.console-lens::after { inset: 8%; border-style: dashed; transform: rotate(39deg) scaleY(.65); }
.console-lens .console-orb { position: absolute; inset: 0; z-index: 1; mix-blend-mode: screen; }
.console-readout {
  position: relative;
  z-index: 2;
  display: grid;
  justify-items: center;
  gap: 4px;
  min-width: 83px;
  padding: 7px 10px;
  border-radius: 9px;
  background: #17121bd9;
  box-shadow: 0 0 10px #120c17ae;
}
.console-readout > span { color: #e7ddea; font-size: 11px; white-space: nowrap; }
.console-readout strong { color: var(--console-tone); font: 700 27px/1 var(--mono); }
.console-readout small { font: 11px/1 "Microsoft YaHei", sans-serif; }

@media (max-width: 650px) {
  .board-console { margin-block: 23px 22px; padding: 12px; }
  .console-keys { gap: 11px 7px; padding: 7px 7px 13px; }
  .board-key { padding: 8px 6px; }
  .key-label { gap: 4px; }
  .key-label svg { width: 15px; }
  .key-label strong { font-size: 13px; }
  .key-label small { font-size: 10px; }
}
</style>
