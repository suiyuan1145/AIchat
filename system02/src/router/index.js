import {createRouter, createWebHistory} from 'vue-router'

import Layout from '../views/layout/index.vue'
import Login from '../views/login/index.vue'
import ChatWindow from '../views/chatWindow/index.vue'
import DirectionResult from '../views/directionResult/index.vue'
import Profile from '../views/profile/index.vue'
import RobotProfile from '../views/robotProfile/index.vue'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
         path: '/', 
         name: '',
         component: Layout, 
         redirect:'/chatWindow',
         children: [
         {path: 'chatWindow', name:'chatWindow',component: ChatWindow},
         {path: 'directionResult', name:'directionResult',component: DirectionResult},
         {path: 'profile', name:'profile',component: Profile},
         {path: 'robotProfile', name:'robotProfile',component: RobotProfile}
        ]
        },
        {path: '/login', name: 'login', component: Login}
    ]
        })

router.beforeEach((to) => {
    const isLoggedIn = !!localStorage.getItem('loginUser')
    if (to.path !== '/login' && !isLoggedIn) {
        return '/login'
    }
    if (to.path === '/login' && isLoggedIn) {
        return '/'
    }
})

export default router
