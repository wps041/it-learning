<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import {
  ChevronRight, Coins, Eye, EyeOff, FileText, LayoutGrid, LogOut, Search, Terminal, X,
} from 'lucide-vue-next'
import { api, send } from './api'
import { primaryPages } from './navigation'
import AppAction from './components/AppAction.vue'
import CommunityView from './views/CommunityView.vue'
import CommandPalette from './components/CommandPalette.vue'
import LandingPage from './views/LandingPage.vue'
import PostDetailView from './views/PostDetailView.vue'
import ResourceLibraryView from './views/ResourceLibraryView.vue'
import PointsCenterView from './views/PointsCenterView.vue'
import { useWorkspacePages } from './composables/useWorkspacePages'

const route = ref(window.location.hash.slice(1))
const view = computed(() => {
  if (route.value.startsWith('post/')) return 'post'
  if (primaryPages.some(page => page.id === route.value)) return route.value
  return 'landing'
})
const boards = ref([])
const posts = ref([])
const user = ref(null)
const {
  resources, history, post, resourceBoard, onlyUnlocked,
  pendingPage, pageError, answer, answerError, loadPage,
} = useWorkspacePages(route, view, user)
const feed = ref(null)
const dialog = ref(null)
const palette = ref(null)
const activePage = computed(() => view.value === 'post' ? 'community' : view.value)
const shortcut = /Mac/i.test(navigator.platform) ? '⌘ K' : 'Ctrl K'

const savedDiscussion = route.value === 'community' ? window.history.state?.discussion : null
const filters = reactive({ board: '', kind: '', search: '', ...savedDiscussion?.filters })
const selectedTopicId = ref(savedDiscussion?.selectedId ?? null)
const page = ref(savedDiscussion?.page ?? 1)
let detailOrigin
let pendingReturn
const pendingList = ref(false)
const listError = ref('')
const totalPosts = computed(() => boards.value.reduce((sum, board) => sum + board.postCount, 0))

const modal = ref('')
const modalError = ref('')
const showPassword = ref(false)
const form = reactive({ username: '', displayName: '', password: '', boardId: '', title: '', body: '', kind: 'ARTICLE' })
const submitting = ref(false)
const notice = ref('')
const selectedResource = ref(null)
let noticeTimer
let listRequest

function navigate(hash) {
  if (route.value === hash) {
    window.scrollTo(0, 0)
  } else {
    window.location.hash = hash
  }
}

let pageTurn
let entrance

function rememberDetailOrigin(event) {
  if (event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return
  const link = event.target.closest('a[href^="#post/"]')
  if (link) detailOrigin = { hash: link.hash.slice(1), top: window.scrollY }
}

function clearPageTurn() {
  pageTurn?.skipTransition()
  pageTurn = undefined
  entrance?.cancel()
  entrance = undefined
  document.documentElement.classList.remove('entering-community', 'switching-inner-page', 'entering-resources', 'entering-points')
}

function onHashChange() {
  const destination = window.location.hash.slice(1)
  const enteringCommunity = view.value === 'landing' && destination === 'community'
  const returningToList = view.value === 'post' && destination === 'community' && detailOrigin?.hash === route.value
  const enteringUtility = destination === 'resources' || destination === 'points'
  const switchingInnerPage = enteringUtility || (view.value !== 'landing' && !returningToList &&
    (destination.startsWith('post/') || primaryPages.some(page => page.id === destination)))
  clearPageTurn()

  async function showDestination() {
    // A second navigation can arrive before the browser has captured the first frame.
    if (destination !== window.location.hash.slice(1)) return
    pendingReturn = null
    if (view.value === 'post' && destination === 'community') {
      selectedTopicId.value = Number(route.value.slice(5))
      if (detailOrigin?.hash === route.value) pendingReturn = detailOrigin
    }
    if (destination !== 'community' && destination !== detailOrigin?.hash) detailOrigin = null
    route.value = destination
    await nextTick()
    if (destination !== window.location.hash.slice(1)) return
    if (!pendingReturn) window.scrollTo(0, 0)
    if (enteringCommunity && document.activeElement === document.body) {
      document.getElementById('feed-title')?.focus({ preventScroll: true })
    }
  }

  if ((!enteringCommunity && !switchingInnerPage) || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    showDestination()
    return
  }

  if (!document.startViewTransition) {
    showDestination().then(() => {
      if (route.value === destination && window.location.hash.slice(1) === destination) {
        entrance = document.querySelector('.forum-main')?.animate([
          { transform: enteringCommunity ? 'translateY(12px)' : 'translateY(6px)', opacity: .85 },
          { transform: 'none', opacity: 1 },
        ], { duration: 220, easing: 'ease-out' })
      }
    })
    return
  }

  const transitionClasses = [enteringCommunity ? 'entering-community' : 'switching-inner-page']
  if (enteringUtility) transitionClasses.push('entering-' + destination)
  document.documentElement.classList.add(...transitionClasses)
  const transition = document.startViewTransition(showDestination)
  pageTurn = transition
  transition.ready.catch(() => {}) // Skipping an interrupted transition rejects ready.
  transition.finished.then(() => {
    if (pageTurn === transition) {
      pageTurn = undefined
      document.documentElement.classList.remove(...transitionClasses)
    }
  })
}

function submitSearch(term) {
  detailOrigin = null
  pendingReturn = null
  filters.board = ''
  filters.kind = ''
  filters.search = term.trim()
  page.value = 1
  navigate('community')
}

function searchBoard(term) {
  showFeedStart()
  filters.search = term.trim()
  page.value = 1
}

function openSearch() {
  if (!modal.value) palette.value?.open()
}

function onShortcut(event) {
  if (event.isComposing || event.repeat || event.altKey || event.shiftKey || modal.value) return
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    openSearch()
  }
}

function showFeedStart() {
  if (feed.value && feed.value.getBoundingClientRect().top < 0) {
    feed.value.scrollIntoView({ block: 'start', behavior: 'instant' })
  }
}

function chooseBoard(id) {
  showFeedStart()
  filters.board = id
  page.value = 1
}

function chooseKind(id) {
  showFeedStart()
  filters.kind = id
  page.value = 1
}

function changePage(value) {
  page.value = value
  feed.value?.scrollIntoView({ block: 'start' })
}

async function loadPosts() {
  listRequest?.abort()
  const request = new AbortController()
  listRequest = request
  pendingList.value = true
  listError.value = ''
  const params = new URLSearchParams({ page: page.value })
  if (filters.board) params.set('board', filters.board)
  if (filters.kind) params.set('kind', filters.kind)
  if (filters.search) params.set('q', filters.search)
  try {
    posts.value = await api('/posts?' + params, { signal: request.signal })
  } catch (error) {
    if (!request.signal.aborted) {
      posts.value = []
      listError.value = error.message
    }
  } finally {
    if (!request.signal.aborted) pendingList.value = false
  }
  await nextTick()
  if (pendingReturn && !request.signal.aborted && !listError.value && view.value === 'community') {
    const row = document.getElementById('topic-link-' + selectedTopicId.value)
    window.scrollTo({ top: pendingReturn.top, behavior: 'instant' })
    row?.focus({ preventScroll: true })
    pendingReturn = null
  }
}

async function refreshMember() {
  try {
    user.value = await api('/me')
  } catch (error) {
    if (error.status === 401) user.value = null
    else throw error
  }
}

async function refreshBoards() {
  boards.value = await api('/boards')
}

function openModal(name) {
  modalError.value = ''
  modal.value = name
}

function closeModal() {
  if (!submitting.value) modal.value = ''
}

function openPublish() {
  if (!user.value) {
    openModal('login')
    return
  }
  Object.assign(form, { boardId: filters.board || boards.value[0]?.id || '', kind: 'ARTICLE', title: '', body: '' })
  openModal('publish')
}

function notify(message) {
  clearTimeout(noticeTimer)
  notice.value = message
  noticeTimer = setTimeout(() => { notice.value = '' }, 3600)
}

async function perform(operation, errorTarget = modalError) {
  if (submitting.value) return
  submitting.value = true
  errorTarget.value = ''
  try {
    await operation()
  } catch (error) {
    errorTarget.value = error.message
  } finally {
    submitting.value = false
  }
}

function submitAuth() {
  const register = modal.value === 'register'
  return perform(async () => {
    const { username, displayName, password } = form
    user.value = await send('/auth/' + (register ? 'register' : 'login'), {
      username: username.trim(), displayName, password,
    })
    form.password = ''
    modal.value = ''
    notify(register ? '注册成功，已获得 20 积分' : '登录成功')
    await loadPage()
  })
}

function logout() {
  return perform(async () => {
    await send('/auth/logout')
    user.value = null
    onlyUnlocked.value = false
    await loadPage()
    notify('已退出登录')
  }, pageError)
}

function publish() {
  return perform(async () => {
    const { boardId, kind, title, body } = form
    const result = await send('/posts', { boardId, kind, title: title.trim(), body: body.trim() })
    modal.value = ''
    navigate('post/' + result.id)
    notify(kind === 'ARTICLE' ? '文章已发布，获得 10 积分' : '问题已发布')
    await Promise.all([refreshMember(), refreshBoards()])
  })
}

function submitAnswer() {
  return perform(async () => {
    await send('/posts/' + post.value.post.id + '/answers', { body: answer.value.trim() })
    answer.value = ''
    notify('解答已发布，获得 5 积分')
    await Promise.all([refreshMember(), loadPage()])
  }, answerError)
}

function redeem(resource) {
  if (!user.value) {
    openModal('login')
    return
  }
  selectedResource.value = resource
  openModal('redeem')
}

function confirmRedeem() {
  return perform(async () => {
    const result = await send('/resources/' + selectedResource.value.id + '/unlock')
    user.value = { ...user.value, points: result.points }
    modal.value = ''
    notify(result.alreadyUnlocked ? '已兑换，可直接下载' : '兑换成功，可直接下载')
    await loadPage()
  })
}

watch([selectedTopicId, filters, page], () => {
  if (window.location.hash === '#community') {
    window.history.replaceState({ ...window.history.state, discussion: {
      selectedId: selectedTopicId.value, filters: { ...filters }, page: page.value,
    } }, '')
  }
})

watch([view, () => filters.board, () => filters.kind, () => filters.search, page], () => {
  if (view.value === 'community') {
    loadPosts()
  } else {
    listRequest?.abort()
    pendingList.value = false
  }
}, { immediate: true })
watch(modal, (value) => {
  showPassword.value = false
  if (value && !dialog.value.open) dialog.value.showModal()
  if (!value && dialog.value.open) dialog.value.close()
  if (value === 'login' || value === 'register') {
    form.password = ''
    dialog.value.querySelector('[autocomplete="username"]')?.focus()
  }
}, { flush: 'post' })

onMounted(async () => {
  window.addEventListener('hashchange', onHashChange)
  window.addEventListener('keydown', onShortcut)
  await Promise.all([refreshBoards(), refreshMember()]).catch(error => { listError.value = error.message })
  await loadPage()
})

onBeforeUnmount(() => {
  clearPageTurn()
  window.removeEventListener('hashchange', onHashChange)
  window.removeEventListener('keydown', onShortcut)
  listRequest?.abort()
  clearTimeout(noticeTimer)
})
</script>

<template>
  <header class="site-header">
    <div class="header-inner shell">
      <a href="#" class="wordmark" aria-label="IT 学习天地首页"><span class="logo"><Terminal :size="21" /></span><span>IT 学习天地</span></a>
      <nav class="desktop-nav" aria-label="主导航">
        <a v-for="item in primaryPages" :key="item.id" :href="'#' + item.id" :aria-current="activePage === item.id ? 'page' : undefined">{{ item.label }}</a>
      </nav>
      <div class="header-tools">
        <button class="command-trigger" type="button" aria-label="打开快速搜索" aria-keyshortcuts="Control+K Meta+K" @click="openSearch">
          <Search :size="17" aria-hidden="true" /><span>搜索文章与问答</span><kbd>{{ shortcut }}</kbd>
        </button>
        <template v-if="user">
          <a href="#points" class="points-chip" :aria-label="'我的积分 ' + user.points"><Coins :size="17" /> <span>{{ user.points }} 积分</span></a>
          <button class="icon-button" type="button" title="退出登录" aria-label="退出登录" @click="logout"><LogOut :size="18" /></button>
        </template>
        <template v-else>
          <AppAction class="small secondary" @click="openModal('login')">登录</AppAction>
          <AppAction class="small primary" @click="openModal('register')">注册</AppAction>
        </template>
      </div>
    </div>
  </header>

  <main :class="{ 'landing-main': view === 'landing', 'forum-main': view !== 'landing' }">
    <LandingPage v-if="view === 'landing'" />
    <section v-else-if="view === 'community'" ref="feed" class="forum-shell" aria-labelledby="feed-title" @click="rememberDetailOrigin">
      <CommunityView v-model:selected-id="selectedTopicId" :boards="boards" :posts="posts" :filters="filters"
        :page="page" :pending="pendingList" :error="listError" :user="user"
        @board="chooseBoard" @kind="chooseKind" @search="searchBoard" @reset="submitSearch('')"
        @page="changePage" @retry="loadPosts" @publish="openPublish" @login="openModal('login')" />
    </section>
    <div v-else class="forum-shell" :class="view === 'post' ? 'reading-workspace' : 'utility-workspace'">
    <section class="workspace-content subpage">
      <PostDetailView v-if="view === 'post'" v-model:answer="answer" :post="post" :user="user"
        :pending-page="pendingPage" :page-error="pageError" :answer-error="answerError" :submitting="submitting"
        @retry="loadPage" @submit-answer="submitAnswer" @login="openModal('login')" />
      <ResourceLibraryView v-else-if="view === 'resources'" v-model:board="resourceBoard" v-model:only-unlocked="onlyUnlocked"
        :boards="boards" :resources="resources" :user="user" :pending-page="pendingPage" :page-error="pageError"
        @retry="loadPage" @redeem="redeem" />
      <PointsCenterView v-else-if="view === 'points'" :user="user" :history="history"
        :pending-page="pendingPage" :page-error="pageError" @retry="loadPage" @login="openModal('login')" />
    </section>
    </div>
  </main>

  <footer class="site-footer" :class="{ 'with-dock': view !== 'landing' }">
    <div v-if="view === 'landing'" class="shell landing-footer">
      <div class="footer-stats">
        <span><LayoutGrid :size="16" aria-hidden="true" /> <strong>{{ boards.length }}</strong> 个技术版块</span>
        <span><FileText :size="16" aria-hidden="true" /> <strong>{{ totalPosts }}</strong> 篇文章与问答</span>
      </div>
      <span class="footer-course">JavaEE 应用开发课程设计</span>
      <a class="footer-points" href="#points">
        <Coins :size="16" aria-hidden="true" /> 积分规则 <ChevronRight :size="14" aria-hidden="true" />
      </a>
    </div>
    <div v-else class="shell workspace-footer">
      <a href="#" class="wordmark"><span class="logo"><Terminal :size="19" /></span> IT 学习天地</a>
      <span>JavaEE 应用开发课程设计</span>
    </div>
  </footer>
  <nav v-if="view !== 'landing'" class="mobile-dock" aria-label="移动导航">
    <a
      v-for="item in primaryPages" :key="item.id" :href="'#' + item.id"
      :aria-label="item.label" :aria-current="activePage === item.id ? 'page' : undefined"
    >
      <component :is="item.icon" :size="20" aria-hidden="true" /><span>{{ item.shortLabel }}</span>
    </a>
    <button type="button" @click="openSearch"><Search :size="20" aria-hidden="true" /><span>搜索</span></button>
  </nav>
  <div v-if="notice" class="toast" role="status">{{ notice }}</div>

  <CommandPalette ref="palette" @navigate="navigate" @search="submitSearch" />

  <dialog ref="dialog" class="dialog" :class="{ 'auth-dialog': modal === 'login' || modal === 'register' }" aria-labelledby="dialog-title" @click.self="closeModal" @cancel.prevent="closeModal">
    <div v-if="modal" class="dialog-inner">
      <button class="icon-button close-dialog" type="button" aria-label="关闭弹窗" @click="closeModal"><X :size="21" /></button>
      <template v-if="modal === 'login' || modal === 'register'">
        <header class="auth-heading">
          <span class="logo" aria-hidden="true"><Terminal :size="23" /></span>
          <h2 id="dialog-title">{{ modal === 'register' ? '注册会员' : '会员登录' }}</h2>
          <p>{{ modal === 'register' ? '注册即可获得 20 积分。' : '登录后可发帖、答疑和兑换资源。' }}</p>
        </header>
        <form class="form auth-form" @submit.prevent="submitAuth">
          <label>用户名
            <input v-model="form.username" required maxlength="24" autocomplete="username" autocapitalize="none" :spellcheck="false" placeholder="输入用户名" :pattern="modal === 'register' ? '[A-Za-z0-9_]{3,24}' : undefined" :aria-describedby="modal === 'register' ? 'username-help' : undefined" />
            <small v-if="modal === 'register'" id="username-help">3–24 位字母、数字或下划线</small>
          </label>
          <label v-if="modal === 'register'">昵称<input v-model="form.displayName" required maxlength="24" autocomplete="nickname" placeholder="在社区里显示的名字" /></label>
          <div class="password-field">
            <label for="auth-password">密码</label>
            <div class="password-input">
              <input id="auth-password" v-model="form.password" :type="showPassword ? 'text' : 'password'" required :minlength="modal === 'register' ? 8 : 1" maxlength="72" :autocomplete="modal === 'register' ? 'new-password' : 'current-password'" placeholder="输入密码" :aria-describedby="modal === 'register' ? 'password-help' : undefined" />
              <button type="button" :aria-label="showPassword ? '隐藏密码' : '显示密码'" @click="showPassword = !showPassword"><component :is="showPassword ? EyeOff : Eye" :size="19" aria-hidden="true" /></button>
            </div>
            <small v-if="modal === 'register'" id="password-help">至少 8 个字符，最多 72 个 UTF-8 字节</small>
          </div>
          <p v-if="modalError" class="auth-error error" role="alert">{{ modalError }}</p>
          <AppAction class="primary" type="submit" :disabled="submitting">{{ submitting ? (modal === 'register' ? '正在注册…' : '正在登录…') : (modal === 'register' ? '创建会员账号' : '登录') }}</AppAction>
        </form>
        <div class="auth-switch">
          <span>{{ modal === 'register' ? '已有账号？' : '还没有账号？' }}</span>
          <button type="button" :disabled="submitting" class="inline-button" @click="openModal(modal === 'register' ? 'login' : 'register')">{{ modal === 'register' ? '去登录' : '去注册' }}</button>
        </div>
      </template>
      <template v-else-if="modal === 'publish'">
        <h2 id="dialog-title">发布内容</h2>
        <p>记录你的技术实践，或向社区提问。</p>
        <form class="form" @submit.prevent="publish">
          <div class="form-row">
            <label>内容类型<select v-model="form.kind" aria-label="内容类型"><option value="ARTICLE">技术文章</option><option value="QUESTION">技术问答</option></select></label>
            <label>版块<select v-model.number="form.boardId" required aria-label="版块"><option disabled value="">请选择版块</option><option v-for="board in boards" :key="board.id" :value="board.id">{{ board.name }}</option></select></label>
          </div>
          <label>标题<input v-model="form.title" required minlength="2" maxlength="100" placeholder="给内容写一个清晰的标题" /></label>
          <label>正文<textarea v-model="form.body" required rows="6" maxlength="8000" placeholder="写下心得、代码思路或问题现象"></textarea></label>
          <p v-if="modalError" class="error" role="alert">{{ modalError }}</p>
          <AppAction class="primary" type="submit" :disabled="submitting">确认发布</AppAction>
        </form>
      </template>
      <template v-else-if="modal === 'redeem'">
        <h2 id="dialog-title">积分兑换</h2>
        <p>{{ selectedResource.title }}</p>
        <dl class="redeem-summary">
          <div><dt>兑换所需</dt><dd>{{ selectedResource.cost }} 积分</dd></div>
          <div><dt>当前余额</dt><dd>{{ user.points }} 积分</dd></div>
          <div v-if="user.points >= selectedResource.cost"><dt>兑换后余额</dt><dd>{{ user.points - selectedResource.cost }} 积分</dd></div>
        </dl>
        <p v-if="modalError" class="error" role="alert">{{ modalError }}</p>
        <template v-if="user.points < selectedResource.cost">
          <p>还差 {{ selectedResource.cost - user.points }} 积分。</p>
          <AppAction class="secondary" href="#points" @click="closeModal">查看积分获取规则</AppAction>
        </template>
        <AppAction v-else class="primary" :disabled="submitting" @click="confirmRedeem">{{ submitting ? '正在兑换…' : '确认兑换' }}</AppAction>
      </template>
    </div>
  </dialog>
</template>
