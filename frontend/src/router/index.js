import { createRouter, createWebHashHistory } from 'vue-router'

// 导入所有页面组件（确保文件存在于 src/views 目录下）
import HomeView from '../views/HomeView.vue'
import QueryView from '../views/QueryView.vue' // 音标查询页面（对应 /query 路径）
import HistoryView from '../views/HistoryView.vue'
import FavoritesView from '../views/FavoritesView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import ProfileView from '../views/ProfileView.vue'
import NotFoundView from '../views/NotFoundView.vue'
import AdminView from '../views/AdminView.vue'
import PictureBookView from '../views/PictureBookView.vue' // 绘本处理页面
import SrsTodayView from '../modules/srs/views/SrsTodayView.vue'
import PronunciationView from '../modules/pronunciation/views/PronunciationView.vue'
import RewardView from '../modules/reward/views/RewardView.vue'
import CommentView from '../modules/comment/views/CommentView.vue'
import ChallengeView from '../modules/quiz/views/ChallengeView.vue'

// 路由规则（关键：path 必须和 App.vue 中 router-link 的 to 属性一致）
const routes = [
    {
        path: '/',
        name: 'home',
        component: HomeView,
        meta: { title: 'Domino - 英语音标查询' }
    },
    {
        path: '/query', // 重点：改为 /query（和导航链接匹配）
        name: 'query',
        component: QueryView, // 对应查询页面组件 QueryView.vue
        meta: { title: '音标查询 - Domino' }
    },
    {
        path: '/history',
        name: 'history',
        component: HistoryView,
        meta: { title: '查询历史 - Domino' }
    },
    {
        path: '/favorites',
        name: 'favorites',
        component: FavoritesView,
        meta: { title: '我的收藏 - Domino' }
    },
    {
        path: '/login',
        name: 'login',
        component: LoginView,
        meta: { title: '登录 - Domino' }
    },
    {
        path: '/register',
        name: 'register',
        component: RegisterView,
        meta: { title: '注册 - Domino' }
    },
    {
        path: '/profile',
        name: 'profile',
        component: ProfileView,
        meta: { title: '个人中心 - Domino' }
    },
    {
        path: '/admin',
        name: 'admin',
        component: AdminView,
        meta: { title: '管理员控制台 - Domino' }
    },
    {
        path: '/picture-book',
        name: 'picture-book',
        component: PictureBookView,
        meta: { title: '绘本处理 - Domino' }
    },
    {
        path: '/srs',
        name: 'srs',
        component: SrsTodayView,
        meta: { title: '今日复习 - Domino' }
    },
    {
        path: '/pronunciation',
        name: 'pronunciation',
        component: PronunciationView,
        meta: { title: '发音检验 - Domino' }
    },
    {
        path: '/rewards',
        name: 'rewards',
        component: RewardView,
        meta: { title: '学习奖励 - Domino' }
    },
    {
        path: '/comments',
        name: 'comments',
        component: CommentView,
        meta: { title: '评论区 - Domino' }
    },
    {
        path: '/challenge',
        name: 'challenge',
        component: ChallengeView,
        meta: { title: '音标闯关 - Domino' }
    },
    {
        path: '/:pathMatch(.*)*',
        name: 'notFound',
        component: NotFoundView,
        meta: { title: '页面未找到 - Domino' }
    }
]

// 创建路由实例
const router = createRouter({
    history: createWebHashHistory(), // 哈希模式（适配静态部署）
    routes
})

// 路由守卫：动态设置页面标题
router.beforeEach((to, from, next) => {
    if (to.meta.title) {
        document.title = to.meta.title
    }
    next()
})

export default router