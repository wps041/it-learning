<script setup>
import { Braces, CornerDownLeft, Terminal } from 'lucide-vue-next'

const keys = [
  { name: 'terminal', icon: Terminal },
  { name: 'braces', icon: Braces },
  { name: 'return', icon: CornerDownLeft },
]
const edges = ['front', 'back', 'left', 'right']
</script>

<template>
  <div class="hardware" aria-hidden="true">
    <div class="rig">
      <div class="pad-shadow"></div>
      <div class="pad solid">
        <i v-for="edge in edges" :key="edge" class="edge" :class="edge"></i>
        <div class="plate face">
          <i v-for="corner in ['nw', 'ne', 'sw', 'se']" :key="corner" class="screw" :class="corner"></i>
          <div class="wells">
            <div v-for="key in keys" :key="key.name" class="well" :class="key.name">
              <div class="cap solid">
                <i v-for="edge in edges" :key="edge" class="edge" :class="edge"></i>
                <div class="keytop face"><component :is="key.icon" :size="25" :stroke-width="2.1" /></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hardware {
  pointer-events: none; position: absolute; inset: 0 0 0 auto; width: 37%;
  display: grid; grid-template: 100% / 100%; place-items: center; perspective: 680px;
}
.rig, .solid, .plate, .wells, .well { transform-style: preserve-3d; }
.rig {
  width: 155px; height: 145px;
  --scale: var(--pad-scale, 1);
  transform: scale3d(var(--scale),var(--scale),var(--scale)) rotateX(43deg) rotateY(-9deg) rotateZ(-26deg);
}
.pad-shadow {
  position: absolute; inset: 3px 1px; border-radius: 18px; background: #001715;
  box-shadow: 4px 11px 14px 5px #001513a8; transform: translate3d(1px, 4px, -20px);
}
.solid { position: absolute; inset: 0; }
.pad {
  --rim: 2px; --depth: 12px; --slope: 12.17px; --angle: 80.54deg;
  --front: #657b70; --back: #bcc8ad; --left: #92a491; --right: #435d55;
}
.face { position: absolute; inset: var(--rim); transform: translateZ(var(--depth)); }
/* Four bevel planes join the full-width base to the inset top face. */
.edge { position: absolute; display: block; }
.front, .back {
  left: 0; width: 100%; height: var(--slope); transform-origin: center top;
  clip-path: polygon(0 0,100% 0,calc(100% - var(--rim)) 100%,var(--rim) 100%);
}
.front { top: 100%; background: var(--front); transform: rotateX(calc(180deg - var(--angle))); }
.back { top: 0; background: var(--back); transform: rotateX(var(--angle)); }
.left, .right {
  top: 0; height: 100%; width: var(--slope); transform-origin: left center;
  clip-path: polygon(0 0,100% var(--rim),100% calc(100% - var(--rim)),0 100%);
}
.left { left: 0; background: var(--left); transform: rotateY(calc(0deg - var(--angle))); }
.right { left: 100%; background: var(--right); transform: rotateY(calc(var(--angle) - 180deg)); }
.plate {
  background: linear-gradient(125deg,#d1dac0,#9baea0 70%,#afc1ac);
  border: 1px solid #e7ecda; box-shadow: inset 0 0 0 2px #afbcaa;
}
.screw {
  position: absolute; width: 5px; height: 5px; border-radius: 50%;
  background: linear-gradient(135deg,#64766a 38%,#35483e 40% 55%,#a7b3a0 58%);
  box-shadow: 0 1px 0 #e2e9d7;
}
.nw, .sw { left: 5px; } .ne, .se { right: 5px; }
.nw, .ne { top: 5px; } .sw, .se { bottom: 5px; }
.wells {
  position: absolute; inset: 12px; display: grid;
  grid-template-columns: 1fr 1fr; grid-template-rows: 1fr .82fr; gap: 6px;
}
.well {
  position: relative; background: #21312c; border-radius: 3px;
  box-shadow: 0 1px 0 #eaf0dd, inset 1px 2px 3px #132723;
  --front: #426357; --back: #97ae96; --left: #6a8875; --right: #36554c;
  --crown: #648575; --lip: #93ab95; --legend: #f0f4de;
}
.cap {
  inset: 3px; --rim: 5px; --depth: 16px; --slope: 16.76px; --angle: 72.65deg;
}
.keytop {
  display: grid; place-items: center; border-radius: 2px; color: var(--legend);
  background: linear-gradient(145deg, #ffffff17, transparent 60%, #ffffff0d), var(--crown);
  box-shadow: inset 0 0 0 1px var(--lip);
}
.braces {
  --front: #97a593; --back: #dae0c9; --left: #bfccb4; --right: #879b8e;
  --crown: #e2e8d3; --lip: #eef1e2; --legend: #385448;
}
.return {
  grid-column: span 2; --front: #97a945; --back: #dfea8c; --left: #bacb65; --right: #82953e;
  --crown: #d9e97c; --lip: #edf4a9; --legend: #354324;
}
.return .keytop { justify-items: end; padding-right: 13px; }
@media (hover: hover) and (pointer: fine) and (prefers-reduced-motion: no-preference) {
  .rig {
    transform: scale3d(var(--scale),var(--scale),var(--scale)) rotateX(var(--pitch,43deg)) rotateY(var(--yaw,-9deg)) rotateZ(var(--roll,-26deg));
    transition: transform 180ms ease-out;
  }
}
</style>
