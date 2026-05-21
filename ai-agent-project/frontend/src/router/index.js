import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据概览' },
      },
      {
        path: 'list',
        name: 'List',
        component: () => import('@/views/SubmissionList.vue'),
        meta: { title: '项目列表' },
      },
      {
        path: 'create',
        name: 'Create',
        component: () => import('@/views/SubmissionForm.vue'),
        meta: { title: '新建提交' },
      },
      {
        path: 'edit/:id',
        name: 'Edit',
        component: () => import('@/views/SubmissionForm.vue'),
        meta: { title: '编辑提交' },
      },
      {
        path: 'detail/:id',
        name: 'Detail',
        component: () => import('@/views/SubmissionDetail.vue'),
        meta: { title: '提交详情' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.afterEach((to) => {
  document.title = `${to.meta.title || ''} - AgentHub`
})

export default router
