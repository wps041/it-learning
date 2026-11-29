<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowUpRight, MessageCircle, PenLine } from 'lucide-vue-next'
import { api } from '../api'
import TopicCover from './TopicCover.vue'

const props = defineProps({ topic: { type: Object, required: true }, user: Object })
defineEmits(['login', 'return-to-list'])
const detail = ref(null)
const failure = ref('')
const retry = ref(0)
const question = computed(() => props.topic.kind === 'QUESTION')
watch([() => props.topic.id, () => props.user, retry], async ([id], _, onCleanup) => {
  const request = new AbortController()
  onCleanup(() => request.abort())
  detail.value = null
  failure.value = ''
  try {
    const result = await api('/posts/' + encodeURIComponent(id), { signal: request.signal })
    if (!request.signal.aborted) detail.value = result
  } catch (error) {
    if (!request.signal.aborted) failure.value = error.message
  }
}, { immediate: true })
</script>

<template>
  <article id="topic-reader" class="topic-reader" data-lenis-prevent tabindex="0" aria-labelledby="reader-title"
    @keydown.esc.stop="$emit('return-to-list')">
    <button class="return-to-list" type="button" @click="$emit('return-to-list')">返回选中的帖子</button>
    <TopicCover :topic="topic" title-id="reader-title" />
    <div class="reader-sheet">
      <div class="reader-byline">
        <strong>{{ topic.author }}</strong><time :datetime="topic.createdAt">{{ topic.createdAt?.slice(0, 10) }}</time>
        <a :href="'#post/' + topic.id">打开详情 <ArrowUpRight :size="15" /></a>
      </div>
      <p v-if="failure" class="reader-state" role="alert">{{ failure }} <button class="inline-button" @click="retry++">重试</button></p>
      <p v-else-if="!detail" class="reader-state" role="status">正在读取正文…</p>
      <template v-else>
        <p class="reader-body">{{ detail.body }}</p>
        <section v-if="question" class="reader-answers" aria-labelledby="reader-answers-title">
          <h3 id="reader-answers-title"><MessageCircle :size="18" /> 解答 <span>{{ detail.answers.length }}</span></h3>
          <div v-for="answer in detail.answers" :key="answer.id" class="reader-answer">
            <div><strong>{{ answer.author }}</strong><time :datetime="answer.createdAt">{{ answer.createdAt?.slice(0, 10) }}</time></div>
            <p>{{ answer.body }}</p>
          </div>
          <p v-if="!detail.answers.length" class="reader-state">还没有解答。</p>
          <button v-if="!user" type="button" class="reply-action" @click="$emit('login')"><PenLine :size="15" /> 登录后解答</button>
          <a v-else-if="detail.canAnswer" class="reply-action" :href="'#post/' + topic.id"><PenLine :size="15" /> 前往写解答</a>
        </section>
      </template>
    </div>
  </article>
</template>

<style scoped>
.topic-reader { min-width: 0; background: #fff; border: 1px solid #cbd7d3; border-radius: 12px; overflow: auto; scrollbar-width: thin; scrollbar-color: #a0b5ad #f4f7f5; max-height: calc(100dvh - 148px); position: sticky; top: 134px; }
.return-to-list { position: absolute; z-index: 1; margin: 8px; padding: 8px 12px; background: white; color: #214b38; border: 1px solid #436653; border-radius: 5px; }
.return-to-list:not(:focus-visible) { clip-path: inset(50%); pointer-events: none; }
.reader-byline, .reader-byline a, .reader-answer > div, .reply-action, .reader-answers h3 { display: flex; gap: 9px; align-items: center; }
.reader-sheet { padding: 0 clamp(21px,2.4vw,36px) 28px; overflow-wrap: anywhere; }
.reader-byline { flex-wrap: wrap; min-height: 61px; border-bottom: 1px solid #dce3df; font-size: 13px; }
.reader-byline strong, .reader-answer strong { color: #314b41; }
.reader-sheet time { color: #586963; font-size: 12px; font-variant-numeric: tabular-nums; }
.reader-byline a { margin-left: auto; color: var(--green); min-height: 36px; }
.reader-body, .reader-answer p { line-height: 1.85; white-space: pre-wrap; }
.reader-body { font-size: 16px; padding-block: 20px 24px; }
.reader-answers { border-top: 1px solid #cfd9d4; padding-top: 17px; }
.reader-answers h3 { font-size: 17px; }
.reader-answers h3 span { color: #586963; font: 500 14px var(--mono); }
.reader-answer { margin-block: 14px; padding: 14px 17px; border-radius: 7px; background: #f1f5ef; font-size: 13px; }
.reader-answer > div { flex-wrap: wrap; }
.reader-answer p { margin-top: 6px; font-size: 14px; }
.reader-state { padding-block: 16px; color: var(--muted); }
.reply-action { width: fit-content; color: #255742; font-size: 13px; font-weight: 600; padding: 8px 11px; border: 1px solid #c0cfc6; border-radius: 5px; background: white; }
.reply-action:hover, .reader-byline a:hover { color: #153f2e; text-decoration: underline; text-underline-offset: 3px; }
@media(max-height: 620px) { .topic-reader { max-height: none; position: static; } }
</style>
