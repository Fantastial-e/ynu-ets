import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { title: '登录', public: true }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { title: '注册', public: true }
    },
    {
        path: '/',
        component: () => import('@/views/layout/MainLayout.vue'),
        redirect: '/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('@/views/dashboard/index.vue'),
                meta: { title: '工作台' }
            },
            // 工单模块
            {
                path: 'ticket/create',
                component: () => import('@/views/ticket/Create.vue'),
                meta: { title: '发起工单' }
            },
            {
                path: 'ticket/my',
                component: () => import('@/views/ticket/List.vue'),
                meta: { title: '我的工单', type: 'my' }
            },
            {
                path: 'ticket/tasks',
                component: () => import('@/views/ticket/List.vue'),
                meta: { title: '待办任务', type: 'tasks' }
            },
            {
                path: 'ticket/all',
                component: () => import('@/views/ticket/List.vue'),
                meta: { title: '全量工单', type: 'all', requiresAdmin: true }
            },
            {
                path: 'ticket/detail/:id',
                component: () => import('@/views/ticket/Detail.vue'),
                meta: { title: '工单详情' }
            },
            // 系统管理：增加看板路由
            {
                path: 'system/kanban',
                component: () => import('@/views/system/Kanban.vue'),
                meta: { title: '数据统计看板', requiresAdmin: true }
            },
            {
                path: 'user-manager',
                component: () => import('@/views/system/User.vue'),
                meta: { title: '用户管理', requiresAdmin: true }
            },
            {
                path: 'system-logs',
                component: () => import('@/views/system/Log.vue'),
                meta: { title: '操作日志', requiresAdmin: true }
            },
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('@/views/system/Profile.vue'),
                meta: { title: '个人中心' }
            }
        ]
    },
    {
        path: '/403',
        component: () => import('@/views/error/403.vue'),
        meta: { title: '无权访问', public: true }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    if (to.meta.public) {
        next()
    } else if (!userStore.token) {
        next('/login')
    } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
        next('/403')
    } else {
        next()
    }
})

export default router