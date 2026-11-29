<script setup>
import { ArrowRight } from 'lucide-vue-next'
import AppAction from '../components/AppAction.vue'
import HoloMosaic from '../components/HoloMosaic.vue'
</script>

<template>
  <section class="hero" aria-labelledby="landing-title">
    <HoloMosaic class="hero-mosaic"
      color="#132f27" metal-color="#e8ebf1" spectrum="full"
      :tile-size="1" :gap="0.08" :scatter="0.3" :tilt="0.35" :saturation="0.1"
      :intensity="1.25" :ripple="0.6" :glitter="0.85" :sheen="0.8" :grain="0.08" :speed="0.5"
      intro mouse-interaction flip-on-click :roundness="0.15" :bevel="0.35" :rotation="0"
      :swirl="1" :bands="1.3" :softness="0.5" :variation="0" filter="none" :filter-size="1"
      :fade="0" :opacity="1" :mouse-strength="1" :mouse-radius="0.25" :light-mode="false" />
    <div class="hero-shade"></div>
    <div class="shell hero-content">
      <h1 id="landing-title"><span>IT</span> 学习天地<span class="hero-dot">.</span></h1>
      <p>分享技术实践，和同学一起解决开发难题。<br class="desktop-break" />发表文章、参与答疑，攒积分兑换学习资料。</p>
      <div class="hero-actions">
        <AppAction class="primary" href="#community">进入学习社区 <ArrowRight :size="18" aria-hidden="true" /></AppAction>
        <AppAction class="secondary" href="#resources">查看资源库 <ArrowRight :size="18" aria-hidden="true" /></AppAction>
      </div>
    </div>
  </section>
</template>
