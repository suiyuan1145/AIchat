<script setup>
import { ref, computed } from 'vue';
import { ElMessageBox , ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import defaultRobotAvatar from '../../assets/default-robot.jpg';

const router = useRouter();
const isLoggedIn = computed(() => {
    return !!localStorage.getItem('loginUser');
});
const loginUser = computed(() => JSON.parse(localStorage.getItem('loginUser') || '{}'));
const defaultAvatar = defaultRobotAvatar;
const logout = () => {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
    }).then(async() => {
        localStorage.removeItem('loginUser');
        ElMessage.success('退出登录成功~');
        router.push('/login');
    }).catch(() => {
        ElMessage.info('已取消退出登录');
        setTimeout(() => {
            ElMessage({
                message: '逗逗你的呀,乖乖重新登录去吧,哈哈',
                type: 'error',
                duration: 5000 // 这里设置停留时间，单位是毫秒。5000 = 5秒
            });
        }, 10000);
        localStorage.removeItem('loginUser');
    });
}
const login = () => {
    router.push('/login');
}
const profile = () => {
    router.push('/profile');
}
const fallbackAvatar = (event) => {
    event.target.src = defaultAvatar;
}
</script>

<template>
    <div class="app-shell">
        <el-container>
            <el-header>
                <strong class="page-title">聊天界面</strong>
                <span>
                    <img
                        v-if="isLoggedIn"
                        class="header-avatar"
                        :src="loginUser.avatarUrl || defaultAvatar"
                        alt="用户头像"
                        @error="fallbackAvatar"
                        @click="profile"
                    >
                    <a v-if="isLoggedIn" href="javascript:void(0)" @click="logout">
                        退出登录
                    </a>
                    <a v-else href="javascript:void(0)" @click="login">
                        登录
                    </a>
                </span>
            </el-header>
            <el-main>
                <router-view></router-view>
            </el-main>
        </el-container>    
    </div>
</template>

<style scoped>
.app-shell {
    min-height: 100vh;
    background-image: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.el-container {
    min-height: 100vh;
    position: relative;
}

.el-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 60px;
    padding: 0 28px;
    background: #fff;
    border-bottom: 1px solid #eef0f4;
}

.el-main {
    padding: 0;
}

.page-title {
    color: #111827;
    font-size: 18px;
}

.el-header span {
    display: flex;
    align-items: center;
    gap: 12px;
}

.el-header a {
    color: #79a8ff;
    font-size: 12px;
    line-height: 1;
    text-decoration: none;
    font-weight: 400;
}

.el-header a:hover {
    color: #4f83f1;
    text-decoration: underline;
}

.header-avatar {
    width: 34px;
    height: 34px;
    border-radius: 50%;
    object-fit: cover;
    border: 2px solid #38bdf8;
    background: #fff;
    cursor: pointer;
}
</style>
