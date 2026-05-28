<script setup>
import { computed, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { directionHistoryApi } from '../../api/sendMessage';
import { getUserProfileApi, updateRobotAvatarApi } from '../../api/user';
import defaultRobotAvatar from '../../assets/default-robot.jpg';

const router = useRouter();
const user = ref(null);
const history = ref([]);
const activeResult = ref(null);

onMounted(async () => {
  await loadRobotInfo();
  await loadHistory();
});

const robotAvatar = computed(() => {
  const avatar = user.value?.robotAvatarUrl;
  if (!avatar || (avatar.startsWith('data:image/') && avatar.length < 100)) {
    return defaultRobotAvatar;
  }
  return avatar;
});

async function loadRobotInfo() {
  const localUser = JSON.parse(localStorage.getItem('loginUser') || '{}');
  if (!localUser.id) {
    router.push('/login');
    return;
  }
  const result = await getUserProfileApi(localUser.id);
  if (result.code) {
    user.value = result.data;
    localStorage.setItem('loginUser', JSON.stringify({ ...localUser, ...result.data, token: localUser.token }));
  } else {
    ElMessage.error(result.msg);
  }
}

async function loadHistory() {
  const localUser = JSON.parse(localStorage.getItem('loginUser') || '{}');
  if (!localUser.id) {
    return;
  }
  const result = await directionHistoryApi(localUser.id);
  if (result.code) {
    history.value = result.data || [];
    activeResult.value = history.value[0] || null;
  } else {
    ElMessage.error(result.msg);
  }
}

function pickRobotAvatar(event) {
  const file = event.target.files?.[0];
  if (!file || !user.value) {
    return;
  }
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件');
    return;
  }
  const reader = new FileReader();
  reader.onload = async () => {
    const result = await updateRobotAvatarApi({
      id: user.value.id,
      robotAvatarUrl: reader.result
    });
    if (result.code) {
      const localUser = JSON.parse(localStorage.getItem('loginUser') || '{}');
      user.value = result.data;
      localStorage.setItem('loginUser', JSON.stringify({ ...localUser, ...result.data, token: localUser.token }));
      ElMessage.success('机器人头像已更新');
    } else {
      ElMessage.error(result.msg);
    }
  };
  reader.readAsDataURL(file);
}

function parseResult(item) {
  try {
    return JSON.parse(item?.resultJson || '{}');
  } catch {
    return {};
  }
}

function topDirections(item) {
  const probabilities = parseResult(item).probabilities || {};
  return Object.entries(probabilities)
    .sort((a, b) => Number(b[1]) - Number(a[1]))
    .slice(0, 3)
    .map(([name, value]) => `${name} ${Math.round(Number(value) * 100)}%`)
    .join('、') || '暂无结果';
}
</script>

<template>
  <section class="robot-page">
    <div class="robot-shell">
      <aside class="robot-side">
        <label class="robot-avatar-picker">
          <img :src="robotAvatar" alt="机器人头像">
          <input type="file" accept="image/*" @change="pickRobotAvatar">
          <span>更换机器人头像</span>
        </label>
        <h1>我的机器人</h1>
        <p>查看 AI 对话判断历史，也可以更换机器人头像。</p>
        <button type="button" @click="router.push('/chatWindow')">返回对话</button>
      </aside>

      <main class="robot-main">
        <header>
          <div>
            <p class="eyebrow">History</p>
            <h2>AI 对话结果历史</h2>
          </div>
        </header>

        <div v-if="history.length" class="history-layout">
          <nav class="history-list">
            <button
              v-for="item in history"
              :key="item.id"
              type="button"
              :class="{ active: activeResult?.id === item.id }"
              @click="activeResult = item"
            >
              <strong>#{{ item.id }}</strong>
              <span>{{ item.createTime }}</span>
              <em>{{ topDirections(item) }}</em>
            </button>
          </nav>

          <article class="history-detail" v-if="activeResult">
            <h3>记录 #{{ activeResult.id }}</h3>
            <p class="time">{{ activeResult.createTime }}</p>
            <p class="reason">{{ activeResult.reason || parseResult(activeResult).reason || '暂无判断依据' }}</p>
            <div class="direction-tags">
              <span v-for="text in topDirections(activeResult).split('、')" :key="text">{{ text }}</span>
            </div>
          </article>
        </div>

        <div v-else class="empty-history">
          <h3>还没有历史结果</h3>
          <p>完成 6 次对话并点击判断后，结果会出现在这里。</p>
        </div>
      </main>
    </div>
  </section>
</template>

<style scoped>
.robot-page {
  min-height: calc(100vh - 80px);
  padding: 28px;
  background: #eef4fb;
}

.robot-shell {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  gap: 22px;
  max-width: 1120px;
  margin: 0 auto;
}

.robot-side,
.robot-main {
  border: 1px solid #d7e1ee;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 14px 36px rgba(15, 23, 42, 0.08);
}

.robot-side {
  padding: 24px;
}

.robot-avatar-picker {
  display: grid;
  justify-items: center;
  gap: 10px;
  cursor: pointer;
  color: #2563eb;
  font-weight: 700;
}

.robot-avatar-picker img {
  width: 132px;
  height: 132px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #38bdf8;
}

.robot-avatar-picker input {
  display: none;
}

h1,
h2,
h3 {
  color: #0f172a;
}

.robot-side h1 {
  margin-top: 24px;
}

.robot-side p,
.empty-history p,
.time {
  color: #64748b;
  line-height: 1.6;
}

button {
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

.robot-side button {
  margin-top: 20px;
  padding: 10px 16px;
  background: #0f172a;
  color: #fff;
  font-weight: 700;
}

.robot-main {
  padding: 24px;
}

.robot-main header {
  padding-bottom: 18px;
  border-bottom: 1px solid #e5edf6;
}

.eyebrow {
  color: #38bdf8;
  font-size: 13px;
  font-weight: 700;
}

.history-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 18px;
  margin-top: 20px;
}

.history-list {
  display: grid;
  gap: 10px;
  align-content: start;
}

.history-list button {
  display: grid;
  gap: 4px;
  padding: 12px;
  text-align: left;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
}

.history-list button.active {
  border-color: #38bdf8;
  background: #eff9ff;
}

.history-list span,
.history-list em {
  color: #64748b;
  font-style: normal;
  font-size: 13px;
}

.history-detail,
.empty-history {
  min-height: 220px;
  padding: 18px;
  border-radius: 8px;
  background: #f8fafc;
}

.reason {
  margin: 14px 0;
  color: #334155;
  line-height: 1.7;
}

.direction-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.direction-tags span {
  padding: 7px 10px;
  border-radius: 999px;
  background: #e0f2fe;
  color: #075985;
  font-weight: 700;
}

@media (max-width: 820px) {
  .robot-shell,
  .history-layout {
    grid-template-columns: 1fr;
  }
}
</style>
