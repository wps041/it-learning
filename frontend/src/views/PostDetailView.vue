<script setup>
import { ArrowLeft, LogIn } from 'lucide-vue-next'
import AppAction from '../components/AppAction.vue'
import TopicCover from '../components/TopicCover.vue'
import { formatDate } from '../formatDate'

defineProps({
  post: Object,
  user: Object,
  pendingPage: Boolean,
  pageError: String,
  answerError: String,
  submitting: Boolean,
})
defineEmits(['retry', 'submit-answer', 'login'])
const answer = defineModel('answer', { type: String, required: true })
</script>

<template>
  <a href="#community" class="back-link"><ArrowLeft :size="17" /> 学习社区</a>
  <p v-if="pendingPage" class="panel state" role="status">正在加载…</p>
  <p v-else-if="pageError" class="panel state error" role="alert">{{ pageError }} <button class="inline-button" type="button" @click="$emit('retry')">重试</button></p>

  <template v-else-if="post">
    <article class="panel full-topic">
      <TopicCover :topic="post.post" heading="h1" />
      <div class="full-topic-content">
        <div class="meta"><strong>{{ post.post.author }}</strong><time :datetime="post.post.createdAt">{{ formatDate(post.post.createdAt) }}</time></div>
        <div class="article-body">{{ post.body }}</div>
      </div>
    </article>
    <section v-if="post.post.kind === 'QUESTION'" class="panel answers" aria-labelledby="answers-title">
      <h2 id="answers-title">{{ post.answers.length }} 个解答</h2>
      <p v-if="!post.answers.length" class="muted">还没有解答。</p>
      <article v-for="item in post.answers" :key="item.id" class="answer">
        <div class="meta"><strong>{{ item.author }}</strong><span>{{ formatDate(item.createdAt) }}</span></div>
        <p>{{ item.body }}</p>
      </article>
      <form v-if="post.canAnswer" class="form answer-form" @submit.prevent="$emit('submit-answer')">
        <label>你的解答<textarea v-model="answer" required maxlength="3000" rows="4" placeholder="写下你的思路、步骤或踩坑经验"></textarea></label>
        <p v-if="answerError" class="error" role="alert">{{ answerError }}</p>
        <AppAction class="primary" :disabled="submitting" type="submit">提交解答 <span class="action-reward">+5 积分</span></AppAction>
      </form>
      <AppAction v-else-if="!user" class="secondary" @click="$emit('login')"><LogIn :size="16" /> 登录后解答</AppAction>
      <p v-else class="muted answer-note">每位会员可以回答其他会员的问题一次。</p>
    </section>
  </template>
</template>
