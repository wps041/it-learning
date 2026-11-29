import { Coffee, Coins, DatabaseZap, GitBranch, LibraryBig, MessagesSquare, PanelsTopLeft } from 'lucide-vue-next'

export const boardIcons = {
  java: Coffee,
  frontend: PanelsTopLeft,
  database: DatabaseZap,
  tools: GitBranch,
}

export const primaryPages = [
  { id: 'community', label: '学习社区', shortLabel: '社区', icon: MessagesSquare },
  { id: 'resources', label: '资源库', shortLabel: '资源库', icon: LibraryBig },
  { id: 'points', label: '积分中心', shortLabel: '积分', icon: Coins },
]
