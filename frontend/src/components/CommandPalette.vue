<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { ArrowUpRight, FileCode2, MessagesSquare, Search, X } from 'lucide-vue-next'
import { api } from '../api'
import { primaryPages } from '../navigation'

const emit = defineEmits(['navigate', 'search'])
const dialog = ref(null)
const input = ref(null)
const opened = ref(false)
const query = ref('')
const matches = ref([])
const pending = ref(false)
const error = ref('')
const active = ref('')
const keyword = computed(() => query.value.trim())

const pages = primaryPages.map(page => ({ ...page, key: 'page-' + page.id, route: page.id }))
const groups = computed(() => {
  if (!keyword.value) return [{ label: '快速前往', entries: pages }]

  const hits = matches.value.map(post => ({
    key: 'post-' + post.id,
    route: 'post/' + post.id,
    label: post.title,
    detail: post.boardName,
    icon: post.kind === 'QUESTION' ? MessagesSquare : FileCode2,
  }))
  return [
    { label: '文章与问答', entries: hits },
    { label: '搜索操作', entries: [{ key: 'search-all', label: '查看全部搜索结果', detail: keyword.value, icon: Search }] },
  ]
})
const entries = computed(() => groups.value.flatMap(group => group.entries))
const activeEntry = computed(() => entries.value.find(entry => entry.key === active.value))
const optionId = key => 'quick-search-' + key

function open() {
  if (dialog.value.open) return
  query.value = ''
  active.value = pages[0].key
  opened.value = true
  dialog.value.showModal()
  input.value.focus()
}

function close() {
  opened.value = false
  if (dialog.value.open) dialog.value.close()
}

function select(entry) {
  close()
  if (entry.route) emit('navigate', entry.route)
  else emit('search', keyword.value)
}

function onKey(event) {
  if (event.isComposing || event.keyCode === 229) return
  if (event.key === 'Enter' && activeEntry.value) {
    event.preventDefault()
    select(activeEntry.value)
    return
  }
  if (!['ArrowUp', 'ArrowDown'].includes(event.key) || !entries.value.length) return
  event.preventDefault()
  const index = entries.value.findIndex(entry => entry.key === active.value)
  const step = event.key === 'ArrowDown' ? 1 : -1
  const next = index < 0
    ? (step === 1 ? 0 : entries.value.length - 1)
    : (index + step + entries.value.length) % entries.value.length
  active.value = entries.value[next].key
  nextTick(() => document.getElementById(optionId(active.value))?.scrollIntoView({ block: 'nearest' }))
}

watch([opened, keyword], ([visible, term], _previous, onCleanup) => {
  matches.value = []
  error.value = ''
  pending.value = Boolean(visible && term)
  active.value = term ? 'search-all' : pages[0].key
  if (!visible || !term) return

  const request = new AbortController()
  const timer = setTimeout(async () => {
    try {
      const results = await api('/posts?' + new URLSearchParams({ q: term }), { signal: request.signal })
      if (request.signal.aborted) return
      matches.value = results.slice(0, 7)
      if (matches.value.length) active.value = 'post-' + matches.value[0].id
    } catch (failure) {
      if (!request.signal.aborted) error.value = failure.message
    } finally {
      if (!request.signal.aborted) pending.value = false
    }
  }, 130)
  onCleanup(() => {
    clearTimeout(timer)
    request.abort()
  })
})

defineExpose({ open })
</script>

<template>
  <dialog ref="dialog" class="command-palette" aria-labelledby="command-title" @click.self="close" @cancel.prevent="close">
    <div class="command-inner">
      <div class="command-heading">
        <h2 id="command-title">快速搜索</h2>
        <button class="icon-button" type="button" aria-label="关闭搜索" @click="close"><X :size="18" /></button>
      </div>
      <div class="command-input">
        <Search :size="19" aria-hidden="true" />
        <input
          ref="input" v-model="query" role="combobox" type="text" maxlength="100"
          aria-label="搜索文章与问答" placeholder="搜索文章与问答" autocomplete="off"
          :aria-expanded="opened" aria-autocomplete="list" aria-controls="command-results"
          :aria-activedescendant="activeEntry ? optionId(activeEntry.key) : undefined"
          @keydown="onKey"
        />
      </div>
      <p v-if="pending" class="command-message" role="status">正在搜索…</p>
      <p v-else-if="error" class="command-message error" role="alert">{{ error }}</p>
      <p v-else-if="keyword && !matches.length" class="command-message" role="status">没有找到匹配的文章或问答。</p>
      <div id="command-results" class="command-results" role="listbox" aria-label="搜索结果">
        <template v-for="group in groups" :key="group.label">
          <div v-if="group.entries.length" class="command-group" role="group" :aria-label="group.label">
            <p aria-hidden="true">{{ group.label }}</p>
            <div
              v-for="entry in group.entries" :id="optionId(entry.key)" :key="entry.key"
              class="command-option" role="option" :aria-selected="active === entry.key"
              @pointerenter="active = entry.key" @mousedown.prevent @click="select(entry)"
            >
              <span class="command-option-icon"><component :is="entry.icon" :size="17" aria-hidden="true" /></span>
              <span class="command-option-text"><strong>{{ entry.label }}</strong><small v-if="entry.detail">{{ entry.detail }}</small></span>
              <ArrowUpRight :size="16" aria-hidden="true" />
            </div>
          </div>
        </template>
      </div>
      <footer class="command-footer">
        <span><kbd>↑</kbd> <kbd>↓</kbd> 选择</span>
        <span><kbd>Enter</kbd> 打开</span>
        <span><kbd>Esc</kbd> 关闭</span>
      </footer>
    </div>
  </dialog>
</template>
