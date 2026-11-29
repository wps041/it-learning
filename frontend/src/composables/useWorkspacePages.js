import { onBeforeUnmount, ref, watch } from 'vue'
import { api } from '../api'

export function useWorkspacePages(route, view, user) {
  const resources = ref([])
  const history = ref([])
  const post = ref(null)
  const resourceBoard = ref('')
  const onlyUnlocked = ref(false)
  const pendingPage = ref(false)
  const pageError = ref('')
  const answer = ref('')
  const answerError = ref('')
  let pageRequest

  async function loadPage() {
    pageRequest?.abort()
    const request = new AbortController()
    pageRequest = request
    pageError.value = ''
    if (view.value === 'landing' || view.value === 'community') {
      pendingPage.value = false
      return
    }
    pendingPage.value = true
    try {
      if (view.value === 'post') {
        post.value = await api('/posts/' + encodeURIComponent(route.value.slice(5)), { signal: request.signal })
      } else if (view.value === 'resources') {
        const query = resourceBoard.value ? '?board=' + resourceBoard.value : ''
        resources.value = await api('/resources' + query, { signal: request.signal })
      } else if (view.value === 'points') {
        history.value = user.value ? await api('/points', { signal: request.signal }) : []
      }
    } catch (error) {
      if (!request.signal.aborted) pageError.value = error.message
    } finally {
      if (!request.signal.aborted) pendingPage.value = false
    }
  }

  watch([route, resourceBoard], () => {
    answer.value = ''
    answerError.value = ''
    loadPage()
  })

  onBeforeUnmount(() => pageRequest?.abort())

  return {
    resources, history, post, resourceBoard, onlyUnlocked,
    pendingPage, pageError, answer, answerError, loadPage,
  }
}
