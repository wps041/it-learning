<script setup>
import { computed } from 'vue'
import { BookOpen, Coins, Download, FileCode2, Layers } from 'lucide-vue-next'
import AppAction from '../components/AppAction.vue'
import UtilityArtwork from '../components/UtilityArtwork.vue'
import { boardIcons } from '../navigation'

const props = defineProps({
  boards: { type: Array, required: true },
  resources: { type: Array, required: true },
  user: Object,
  pendingPage: Boolean,
  pageError: String,
})
defineEmits(['retry', 'redeem'])

const resourceBoard = defineModel('board', { type: [String, Number], required: true })
const onlyUnlocked = defineModel('onlyUnlocked', { type: Boolean, required: true })
const boardCodes = computed(() => Object.fromEntries(props.boards.map(board => [board.id, board.code])))
const visibleResources = computed(() => onlyUnlocked.value
  ? props.resources.filter(item => item.unlocked)
  : props.resources)
</script>

<template>
  <header class="utility-heading">
    <div><h1>资源库</h1><p>用积分兑换学习资料，兑换后可再次下载。</p></div>
    <div class="catalog-heading-tools">
      <UtilityArtwork kind="files" />
      <a href="#points" class="points-chip"><Coins :size="17" aria-hidden="true" /> {{ user ? user.points + ' 积分' : '积分规则' }}</a>
    </div>
  </header>
  <nav class="catalog-tabs" aria-label="资源版块">
    <button type="button" :aria-pressed="resourceBoard === ''" @click="resourceBoard = ''"><Layers :size="17" aria-hidden="true" /> 全部版块</button>
    <button v-for="board in boards" :key="board.id" type="button" :aria-pressed="resourceBoard === board.id" @click="resourceBoard = board.id">
      <component :is="boardIcons[board.code] || BookOpen" :size="17" aria-hidden="true" /> {{ board.name }}
    </button>
  </nav>
  <div class="catalog-heading">
    <h2>{{ boards.find(board => board.id === resourceBoard)?.name || '全部资料' }} <small v-if="!pendingPage && !pageError">{{ visibleResources.length }} 份</small></h2>
    <label v-if="user" class="access-filter"><input v-model="onlyUnlocked" type="checkbox" /> 只看已兑换</label>
  </div>
  <p v-if="pendingPage" class="catalog-state" role="status">正在加载资料…</p>
  <p v-else-if="pageError" class="catalog-state error" role="alert">{{ pageError }} <button type="button" class="inline-button" @click="$emit('retry')">重试</button></p>
  <div v-else-if="!visibleResources.length" class="catalog-state">
    <p>{{ onlyUnlocked ? '这个版块还没有已兑换的资料。' : '这个版块暂时没有资料。' }}</p>
    <button v-if="onlyUnlocked" type="button" class="inline-button" @click="onlyUnlocked = false">查看这个版块的全部资料</button>
    <button v-else-if="resourceBoard" type="button" class="inline-button" @click="resourceBoard = ''">查看全部版块</button>
  </div>
  <ul v-else class="catalog-list">
    <li v-for="item in visibleResources" :key="item.id" class="catalog-row" :data-board="boardCodes[item.boardId]">
      <span class="catalog-icon" aria-hidden="true"><component :is="boardIcons[boardCodes[item.boardId]] || BookOpen" :size="24" /></span>
      <div class="catalog-copy">
        <h3>{{ item.title }}</h3><p>{{ item.description }}</p>
        <div class="catalog-meta"><span>{{ item.boardName }}</span><span><FileCode2 :size="14" aria-hidden="true" /> {{ item.filename }}</span></div>
      </div>
      <div class="catalog-action">
        <AppAction v-if="item.unlocked" class="secondary" :href="'/api/resources/' + item.id + '/file'"><Download :size="16" aria-hidden="true" /> 下载文件</AppAction>
        <AppAction v-else class="secondary" @click="$emit('redeem', item)"><Coins :size="16" aria-hidden="true" /> {{ item.cost }} 积分兑换</AppAction>
      </div>
    </li>
  </ul>
</template>
