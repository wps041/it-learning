<script setup>
import { ChevronRight, Coins } from 'lucide-vue-next'
import AppAction from '../components/AppAction.vue'
import UtilityArtwork from '../components/UtilityArtwork.vue'
import { formatDate } from '../formatDate'

defineProps({
  user: Object,
  history: { type: Array, required: true },
  pendingPage: Boolean,
  pageError: String,
})
defineEmits(['retry', 'login'])

const labels = { REGISTER: '注册', ARTICLE: '发文', ANSWER: '解答', DOWNLOAD: '兑换' }
</script>

<template>
  <header class="utility-heading"><div><h1>积分中心</h1><p>查看余额、获取规则和积分明细。</p></div></header>
  <div class="account-grid">
    <section class="balance-panel" aria-labelledby="balance-title">
      <UtilityArtwork kind="coins" />
      <h2 id="balance-title"><Coins :size="21" aria-hidden="true" /> 可用积分</h2>
      <strong v-if="user">{{ user.points }}</strong>
      <p v-else>登录后可查看个人余额和积分明细。</p>
      <AppAction v-if="user" class="balance-action" href="#resources">浏览可兑换资料 <ChevronRight :size="16" aria-hidden="true" /></AppAction>
      <AppAction v-else class="balance-action" @click="$emit('login')">登录查看</AppAction>
    </section>
    <section class="earning-panel" aria-labelledby="earning-title">
      <h2 id="earning-title">获取积分</h2>
      <ul><li>注册会员<span>+20</span></li><li>发布文章<span>+10</span></li><li>解答问题<span>+5</span></li></ul>
      <a class="text-link" href="#community">前往学习社区 <ChevronRight :size="15" aria-hidden="true" /></a>
    </section>
  </div>
  <section class="account-ledger" aria-labelledby="ledger-title">
    <h2 id="ledger-title">积分明细</h2>
    <p v-if="pendingPage" class="catalog-state" role="status">正在加载积分明细…</p>
    <p v-else-if="pageError" class="catalog-state error" role="alert">{{ pageError }} <button type="button" class="inline-button" @click="$emit('retry')">重试</button></p>
    <p v-else-if="!user" class="catalog-state">登录后可查看发文、解答及兑换记录。</p>
    <p v-else-if="!history.length" class="catalog-state">暂无积分记录。</p>
    <div v-else class="ledger-scroll" tabindex="0" role="region" aria-label="积分明细表">
      <table>
        <thead><tr><th scope="col">事项</th><th scope="col">变动</th><th scope="col">余额</th><th scope="col">日期</th></tr></thead>
        <tbody><tr v-for="item in history" :key="item.id">
          <td><strong>{{ item.description }}</strong><small>{{ labels[item.eventType] }}</small></td>
          <td :class="item.delta > 0 ? 'positive' : 'negative'">{{ item.delta > 0 ? '+' : '' }}{{ item.delta }}</td>
          <td>{{ item.balance }}</td><td><time :datetime="item.createdAt">{{ formatDate(item.createdAt) }}</time></td>
        </tr></tbody>
      </table>
    </div>
  </section>
</template>
