<script setup>
import { BookOpen, ChevronRight, LibraryBig, ListFilter, PanelRightClose, PanelRightOpen } from 'lucide-vue-next'
import { boardIcons } from '../navigation'

defineProps({
  collapsed: Boolean,
  boards: { type: Array, required: true },
  activePage: { type: String, required: true },
  activeBoard: { type: [String, Number], required: true },
})
defineEmits(['toggle', 'board'])
</script>

<template>
  <aside class="workspace-sidebar" :data-collapsed="collapsed" aria-label="版块导航">
    <div class="sidebar-heading">
      <h2 v-if="!collapsed">技术版块</h2>
      <button class="icon-button" type="button" :aria-label="collapsed ? '展开侧栏' : '收起侧栏'"
        :title="collapsed ? '展开侧栏' : '收起侧栏'" :aria-expanded="!collapsed" @click="$emit('toggle')">
        <component :is="collapsed ? PanelRightOpen : PanelRightClose" :size="17" />
      </button>
    </div>
    <div class="board-index" role="group" aria-label="选择技术版块">
      <button type="button" class="all-boards" :aria-pressed="activeBoard === ''" aria-label="全部版块" title="全部版块" @click="$emit('board', '')">
        <ListFilter :size="17" /><span v-if="!collapsed">全部版块</span>
      </button>
      <button v-for="board in boards" :key="board.id" type="button" :data-board="board.code"
        :aria-label="board.name" :title="board.name" :aria-pressed="activeBoard === board.id" @click="$emit('board', board.id)">
        <span class="board-symbol"><component :is="boardIcons[board.code] || BookOpen" :size="19" /></span>
        <span v-if="!collapsed" class="board-copy"><strong>{{ board.name }}</strong><small>{{ board.description }}</small></span>
        <span v-if="!collapsed && activePage === 'community'" class="board-count">{{ board.postCount }}</span>
      </button>
    </div>
    <a v-if="!collapsed && activePage !== 'resources'" class="library-link" href="#resources">
      <LibraryBig :size="20" /><span>浏览学习资源</span><ChevronRight :size="16" />
    </a>
  </aside>
</template>
