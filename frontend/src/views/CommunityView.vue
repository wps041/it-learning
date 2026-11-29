<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { BookOpen, ChevronRight, Layers, MessageCircle, PenLine, Search, X } from 'lucide-vue-next'
import Lenis from 'lenis'
import 'lenis/dist/lenis.css'
import { boardIcons } from '../navigation'
import CommunityReader from '../components/CommunityReader.vue'
import AppAction from '../components/AppAction.vue'

const props = defineProps({
  boards: { type: Array, required: true },
  posts: { type: Array, required: true },
  filters: { type: Object, required: true },
  page: { type: Number, required: true },
  pending: Boolean,
  error: String,
  user: Object,
})
const emit = defineEmits(['board', 'kind', 'search', 'reset', 'page', 'retry', 'publish', 'login'])
const kinds = [{ id: '', label: '全部' }, { id: 'QUESTION', label: '问答' }, { id: 'ARTICLE', label: '文章' }]
const total = computed(() => props.boards.reduce((count, board) => count + board.postCount, 0))
const query = ref(props.filters.search)
watch(() => props.filters.search, value => { query.value = value })
const activeId = defineModel('selectedId', { type: Number, default: null })
const selected = computed(() => props.posts.find(item => item.id === activeId.value) || props.posts[0])
const desktop = matchMedia('(min-width: 900px)')
const split = ref(desktop.matches)
const reduced = matchMedia('(prefers-reduced-motion: reduce)')
let scroller
function updateWidth() { split.value = desktop.matches }
function syncScroll() {
  scroller?.destroy()
  scroller = reduced.matches ? undefined : new Lenis({
    autoRaf: true, autoToggle: true, naiveDimensions: true, lerp: .115, syncTouch: false,
    prevent: node => node.tagName === 'DIALOG',
  })
}
onMounted(() => {
  syncScroll()
  desktop.addEventListener('change', updateWidth)
  reduced.addEventListener('change', syncScroll)
})
onBeforeUnmount(() => {
  desktop.removeEventListener('change', updateWidth)
  reduced.removeEventListener('change', syncScroll)
  scroller?.destroy()
})
async function openTopic(event, item) {
  if (!split.value || event.ctrlKey || event.metaKey || event.altKey || event.shiftKey || event.button !== 0) return
  event.preventDefault()
  activeId.value = item.id
  if (event.detail === 0) {
    await nextTick()
    document.getElementById('topic-reader')?.focus()
  }
}
function focusSelectedTopic() {
  document.getElementById('topic-link-' + selected.value?.id)?.focus()
}
const currentYear = String(new Date().getFullYear())
function shortDate(value) {
  return value?.slice(0, 4) === currentYear ? value.slice(5, 10) : value?.slice(0, 10)
}
function clearSearch() {
  query.value = ''
  emit('search', '')
}
</script>

<template>
  <div class="discussion-desk">
    <header class="desk-mast">
      <div>
        <h1 id="feed-title" tabindex="-1">学习社区</h1>
        <p v-if="boards.length">{{ boards.length }} 个技术版块 <span aria-hidden="true">/</span> {{ total }} 篇文章与问答</p>
      </div>
      <AppAction class="primary publish-action" @click="emit('publish')"><PenLine :size="16" /> 发布内容</AppAction>
    </header>
    <nav class="board-strip" aria-label="技术版块">
      <button type="button" :aria-pressed="filters.board === ''" @click="emit('board', '')"><Layers :size="16" /> 全部版块 <small>{{ total }}</small></button>
      <button v-for="board in boards" :key="board.id" type="button" :aria-pressed="filters.board === board.id" :title="board.description" @click="emit('board', board.id)">
        <component :is="boardIcons[board.code] || BookOpen" :size="17" /> {{ board.name }} <small>{{ board.postCount }}</small>
      </button>
    </nav>
    <div class="desk-columns">
      <section class="topic-index" aria-labelledby="topic-list-title">
        <div class="index-heading">
          <h2 id="topic-list-title">{{ filters.search ? '搜索结果' : '最新讨论' }}</h2>
          <div class="kind-switch" role="group" aria-label="内容类型"><button v-for="kind in kinds" :key="kind.id" :aria-pressed="filters.kind === kind.id" @click="emit('kind',kind.id)">{{ kind.label }}</button></div>
        </div>
        <form class="index-search" role="search" aria-label="筛选讨论" @submit.prevent="emit('search',query.trim())">
          <input v-model="query" type="text" maxlength="100" aria-label="搜索当前版块的帖子" placeholder="搜索当前版块的帖子" />
          <button v-if="query || filters.search" type="button" aria-label="清除关键词" @click="clearSearch"><X :size="15" /></button>
          <button type="submit" aria-label="搜索帖子"><Search :size="17" /></button>
        </form>
        <p v-if="pending" class="index-state" role="status">正在加载讨论…</p>
        <p v-else-if="error" class="index-state" role="alert">{{ error }} <button class="inline-button" @click="emit('retry')">重试</button></p>
        <div v-else-if="!posts.length" class="index-state" role="status"><p>当前条件下没有找到帖子。</p><button v-if="filters.board || filters.kind || filters.search" class="inline-button" @click="emit('reset')">查看全部讨论</button></div>
        <ul v-else class="topic-list">
          <li v-for="item in posts" :key="item.id">
            <a :id="'topic-link-' + item.id" :href="'#post/' + item.id" :aria-current="split && selected?.id === item.id ? 'true' : undefined" :aria-labelledby="'topic-' + item.id" :aria-describedby="'topic-meta-' + item.id" @click="openTopic($event,item)">
              <h3 :id="'topic-' + item.id">{{ item.title }}</h3>
              <div :id="'topic-meta-' + item.id" class="topic-info">
                <span class="topic-kind" :class="{ question: item.kind === 'QUESTION' }">{{ item.kind === 'QUESTION' ? '问答' : '文章' }}</span>
                <span>{{ item.boardName }}</span><span class="topic-author">{{ item.author }}</span>
                <time v-if="item.createdAt" :datetime="item.createdAt" :title="item.createdAt.slice(0, 10)">{{ shortDate(item.createdAt) }}</time>
                <span v-if="item.kind === 'QUESTION'" class="answer-count" :class="{ unanswered: !item.answerCount }"><MessageCircle :size="13" aria-hidden="true" />{{ item.answerCount ? item.answerCount + ' 个解答' : '待解答' }}</span>
              </div>
              <ChevronRight class="topic-chevron" :size="16" aria-hidden="true" />
            </a>
          </li>
        </ul>
        <div v-if="!pending && !error && (page > 1 || posts.length === 30)" class="pagination">
          <AppAction class="small" :disabled="page === 1" @click="emit('page',page-1)">上一页</AppAction><span>第 {{ page }} 页</span>
          <AppAction class="small" :disabled="posts.length < 30" @click="emit('page',page+1)">下一页</AppAction>
        </div>
      </section>
      <CommunityReader v-if="split && selected && !pending && !error" :key="selected.id" :topic="selected" :user="user" @return-to-list="focusSelectedTopic" @login="emit('login')" />
    </div>
  </div>
</template>

<style scoped>
.discussion-desk { --desk-ink: #142e2b; --desk-line: #cdd9d2; color: var(--desk-ink); }
.desk-mast { display: flex; align-items: center; justify-content: space-between; gap: 20px; padding-block: 22px 18px; }
.desk-mast > div { display: flex; align-items: baseline; flex-wrap: wrap; gap: 6px 18px; }
.desk-mast h1 { font: 750 clamp(36px,3.4vw,48px)/1.12 "Microsoft YaHei","PingFang SC",sans-serif; letter-spacing: -.035em; }
.desk-mast p { font-size: 14px; color: #526961; }
.desk-mast p span { padding-inline: 5px; color: #788b80; }
.board-strip, .board-strip button, .kind-switch, .index-heading, .index-search, .topic-info, .answer-count { display: flex; align-items: center; }
.publish-action.primary { --button-fill: #173f35; --button-edge: #173f35; border-radius: 7px; min-height: 44px; padding-inline: 18px; }
.board-strip { position: sticky; top: 66px; z-index: 2; gap: clamp(6px,2vw,32px); border-block: 1px solid var(--desk-line); background: #f2f5ef; overflow-x: auto; scrollbar-width: thin; }
.board-strip button { position: relative; gap: 8px; flex: none; border: 0; background: transparent; min-height: 54px; padding: 0 9px; color: #40594e; font-size: 14px; white-space: nowrap; }
.board-strip small { font: 12px var(--mono); color: #586b60; }
.board-strip button[aria-pressed="true"] { color: #173e32; font-weight: 750; }
.board-strip button[aria-pressed="true"]::after { content: ""; position: absolute; inset: auto 8px 0; height: 3px; background: #336e52; }
.board-strip button:hover { background: #e3ece1; }
.board-strip button:focus-visible { outline-offset: -3px; }
.desk-columns { display: grid; grid-template-columns: minmax(0, .84fr) minmax(0,1.35fr); align-items: start; gap: clamp(24px,3vw,45px); padding-block: 23px 50px; }
.topic-index { min-width: 0; }
.index-heading { justify-content: space-between; gap: 10px; margin-bottom: 14px; }
.index-heading h2 { font-size: 23px; letter-spacing: -.03em; }
.kind-switch { gap: 2px; padding: 2px; background: #e3eae1; border-radius: 6px; }
.kind-switch button { min-height: 32px; padding-inline: 11px; background: transparent; border: 1px solid transparent; color: #4c6155; font-size: 13px; border-radius: 4px; }
.kind-switch button[aria-pressed="true"] { background: #fff; border-color: #ced8cc; color: #183f33; font-weight: 700; }
.kind-switch button:hover { color: #153628; text-decoration: underline; }
.index-search { min-width: 0; padding: 0 4px 0 12px; margin-bottom: 12px; border-radius: 5px; border: 1px solid #bdcdc3; background: #fff; }
.index-search:focus-within { outline: 2px solid #477a5d; }
.index-search input { min-width: 0; flex: 1; color: #223d30; border: 0; outline: none; background: transparent; font-size: 13px; min-height: 38px; }
.index-search input::placeholder { color: #617567; }
.index-search button { display: grid; place-items: center; width: 34px; height: 34px; border: 0; border-radius: 4px; background: transparent; color: #4a6456; }
.index-search button:hover { background: #eaf1e8; }
.topic-list { padding: 0; list-style: none; }
.topic-list li + li { border-top: 1px solid #d6dfd6; }
.topic-list a { position: relative; display: block; padding: 15px 32px 15px 12px; border-radius: 5px; scroll-margin-top: 140px; }
.topic-list a:hover { background: #e9eee6; }
.topic-list a[aria-current="true"] { background: #dae8dc; }
.topic-list h3 { font-size: clamp(16px,1.25vw,19px); line-height: 1.5; font-weight: 650; overflow-wrap: anywhere; }
.topic-info { gap: 8px; flex-wrap: wrap; margin-top: 8px; color: #52675a; font-size: 12px; }
.topic-kind { color: #385f4b; font-weight: 650; }
.topic-kind.question { color: #79602e; }
.topic-author { border-left: 1px solid #aabaac; padding-left: 8px; overflow-wrap: anywhere; }
.answer-count { gap: 4px; margin-left: auto; font-variant-numeric: tabular-nums; }
.topic-info time { font-variant-numeric: tabular-nums; }
.answer-count.unanswered { color: #795b2e; font-weight: 650; }
.topic-chevron { position: absolute; top: 19px; right: 10px; color: #456750; opacity: 0; }
.topic-list a:is(:hover,:focus-visible,[aria-current="true"]) .topic-chevron { opacity: 1; }
.index-state { padding: 23px 10px; color: #52695b; font-size: 14px; line-height: 1.8; }
@media (max-width: 899px) {
  .desk-columns { display: block; }
  .board-strip { gap: 7px; }
  .topic-list a { padding-block: 17px; }
  .topic-chevron { opacity: .7; }
}
@media (max-width: 740px) {
  .desk-mast { padding-block: 24px 17px; align-items: center; gap: 10px; }
  .desk-mast h1 { font-size: 36px; }
  .desk-mast > div { display: grid; }
  .desk-mast p { font-size: 12px; }
  .publish-action.primary { padding-inline: 12px; }
  .board-strip { top: 55px; gap: 5px; }
  .board-strip button { min-height: 45px; padding-inline: 7px; }
  .board-strip small { display: none; }
  .desk-columns { padding-top: 18px; }
  .kind-switch button, .index-search button { min-height: 40px; }
}
</style>
