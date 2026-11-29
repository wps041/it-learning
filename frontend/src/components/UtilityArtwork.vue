<script setup>
import { Coins, FileCode2 } from 'lucide-vue-next'

defineProps({ kind: { type: String, required: true } })
</script>

<template>
  <div class="utility-art" :class="'art-' + kind" aria-hidden="true">
    <div v-if="kind === 'files'" class="object files-object">
      <span class="file-sheet sheet-back"></span>
      <span class="file-sheet sheet-middle"></span>
      <span class="file-sheet sheet-front"><FileCode2 :size="29" :stroke-width="1.55" /></span>
    </div>
    <div v-else class="object coins-object">
      <div v-for="coin in ['rear', 'front']" :key="coin" class="coin" :class="coin">
        <span v-for="layer in 8" :key="layer" class="coin-edge" :style="{ '--layer': layer - 1 }"></span>
        <span class="coin-face"><Coins :size="25" :stroke-width="1.7" /></span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.utility-art {
  display: grid;
  place-items: center;
  perspective: 430px;
  pointer-events: none;
  width: 122px;
  height: 77px;
}
.object, .coin { position: relative; transform-style: preserve-3d; }
.files-object {
  width: 63px;
  height: 63px;
  transform: rotateX(29deg) rotateY(-23deg) rotateZ(18deg);
}
.file-sheet {
  position: absolute;
  inset: 0 6px;
  display: grid;
  place-items: center;
  border: 1px solid #527265;
  border-radius: 4px;
}
.sheet-back {
  background: #416356;
  transform: translate3d(-15px, 5px, -16px);
  box-shadow: 3px 8px 8px #1c443338;
}
.sheet-middle { background: #8aab98; transform: translate3d(-7px, 2px, -8px); }
.sheet-front {
  color: #21503f;
  background: linear-gradient(140deg,#f6f6e8,#d7e6d8);
  box-shadow: 1px 2px 0 #6f9484;
}
.art-coins { width: 133px; height: 105px; }
.coins-object {
  width: 109px;
  height: 85px;
  transform: rotateX(36deg) rotateY(-24deg) rotateZ(-14deg);
}
.coin { position: absolute; width: 62px; height: 62px; }
.coin.rear { top: 17px; left: 42px; transform: translateZ(-8px); }
.coin.front { top: 8px; left: 9px; transform: translateZ(6px); }
.coin-edge, .coin-face { position: absolute; inset: 0; border-radius: 50%; }
.coin-edge {
  background: #718947;
  border: 1px dotted #d1dc88;
  transform: translateZ(calc(var(--layer) * 1px));
}
.coin-face {
  display: grid;
  place-items: center;
  color: #3f562a;
  background: linear-gradient(145deg,#ecf4b8,#bfd475 72%,#9fbd60);
  border: 1px solid #eff8bd;
  box-shadow: inset 0 0 0 4px #c9df87, inset 0 0 0 5px #849b56;
  transform: translateZ(8px);
}
@media (hover: hover) and (pointer: fine) and (prefers-reduced-motion: no-preference) {
  .object, .file-sheet, .coin { transition: transform 280ms cubic-bezier(.2,.72,.25,1); }
  :global(.utility-heading:hover .files-object) { transform: rotateX(21deg) rotateY(-34deg) rotateZ(11deg); }
  :global(.utility-heading:hover .files-object .sheet-back) { transform: translate3d(-23px, 5px, -20px); }
  :global(.balance-panel:hover .coins-object) { transform: rotateX(29deg) rotateY(-34deg) rotateZ(-8deg); }
  :global(.balance-panel:hover .coins-object .coin.front) { transform: translate3d(-3px,-5px,13px); }
}
</style>
