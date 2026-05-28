<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { getUserProfileApi, updateAvatarApi, updateUserProfileApi } from '../../api/user';
import defaultRobotAvatar from '../../assets/default-robot.jpg';

const router = useRouter();
const profile = ref(null);
const editForm = ref({});
const isEditing = ref(false);
const defaultAvatar = defaultRobotAvatar;

onMounted(loadProfile);

async function loadProfile() {
  const localUser = JSON.parse(localStorage.getItem('loginUser') || '{}');
  if (!localUser.id) {
    router.push('/login');
    return;
  }
  const result = await getUserProfileApi(localUser.id);
  if (result.code) {
    setProfile(result.data, localUser.token);
  } else {
    ElMessage.error(result.msg);
  }
}

function pickAvatar(event) {
  const file = event.target.files?.[0];
  if (!file || !profile.value) {
    return;
  }
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件');
    return;
  }
  const reader = new FileReader();
  reader.onload = async () => {
    const result = await updateAvatarApi({
      id: profile.value.id,
      avatarUrl: reader.result
    });
    if (result.code) {
      profile.value = result.data;
      const localUser = JSON.parse(localStorage.getItem('loginUser') || '{}');
      setProfile(result.data, localUser.token);
      ElMessage.success('头像已更新');
    } else {
      ElMessage.error(result.msg);
    }
  };
  reader.readAsDataURL(file);
}

function fallbackAvatar(event) {
  event.target.src = defaultAvatar;
}

function startEdit() {
  editForm.value = {
    id: profile.value.id,
    name: profile.value.name || '',
    age: profile.value.age || '',
    gender: profile.value.gender || '',
    university: profile.value.university || '',
    email: profile.value.email || '',
    major: profile.value.major || ''
  };
  isEditing.value = true;
}

function cancelEdit() {
  isEditing.value = false;
  editForm.value = {};
}

async function saveProfile() {
  const message = validateProfile();
  if (message) {
    ElMessage.error(message);
    return;
  }
  const payload = {
    ...editForm.value,
    age: editForm.value.age === '' ? null : Number(editForm.value.age)
  };
  const result = await updateUserProfileApi(payload);
  if (result.code) {
    const localUser = JSON.parse(localStorage.getItem('loginUser') || '{}');
    setProfile(result.data, localUser.token);
    isEditing.value = false;
    ElMessage.success('资料已更新');
  } else {
    ElMessage.error(result.msg || '格式不符合');
  }
}

function setProfile(data, token) {
  profile.value = data;
  editForm.value = { ...data };
  localStorage.setItem('loginUser', JSON.stringify({ ...data, token }));
}

function validateProfile() {
  if (!/^[\u4e00-\u9fa5A-Za-z0-9_]{2,20}$/.test(editForm.value.name || '')) {
    return '昵称格式不符合：请输入2-20位中文、字母、数字或下划线';
  }
  if (editForm.value.age !== '' && editForm.value.age !== null && editForm.value.age !== undefined) {
    const age = Number(editForm.value.age);
    if (!Number.isInteger(age) || age < 1 || age > 120) {
      return '年龄格式不符合：请输入1-120之间的数字';
    }
  }
  if (editForm.value.gender && !/^(男|女|保密|male|female|unknown)$/.test(editForm.value.gender)) {
    return '性别格式不符合：请输入男、女或保密';
  }
  if (editForm.value.university && editForm.value.university.length > 64) {
    return '学校格式不符合：最多64个字符';
  }
  if (editForm.value.major && editForm.value.major.length > 64) {
    return '专业格式不符合：最多64个字符';
  }
  if (editForm.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(editForm.value.email)) {
    return '邮箱格式不符合';
  }
  return '';
}
</script>

<template>
  <section class="profile-page">
    <div class="profile-card" v-if="profile">
      <header>
        <label class="avatar-picker">
          <img :src="profile.avatarUrl || defaultAvatar" alt="用户头像" @error="fallbackAvatar">
          <input type="file" accept="image/*" @change="pickAvatar">
          <span>更换头像</span>
        </label>
        <div>
          <p class="eyebrow">User Profile</p>
          <h1>{{ profile.name || profile.account }}</h1>
          <p>{{ profile.email || '未填写邮箱' }}</p>
        </div>
      </header>

      <div class="info-grid">
        <div><span>账号</span><strong>{{ profile.account || '-' }}</strong></div>
        <div><span>年龄</span><strong>{{ profile.age || '-' }}</strong></div>
        <div><span>性别</span><strong>{{ profile.gender || '-' }}</strong></div>
        <div><span>学校</span><strong>{{ profile.university || '-' }}</strong></div>
        <div><span>专业</span><strong>{{ profile.major || '-' }}</strong></div>
        <div><span>注册时间</span><strong>{{ profile.enterTime || '-' }}</strong></div>
      </div>

      <form v-if="isEditing" class="edit-form" @submit.prevent="saveProfile">
        <label>
          <span>昵称</span>
          <input v-model.trim="editForm.name" placeholder="2-20位中文、字母、数字或下划线">
        </label>
        <label>
          <span>年龄</span>
          <input v-model="editForm.age" placeholder="1-120之间的数字">
        </label>
        <label>
          <span>性别</span>
          <select v-model="editForm.gender">
            <option value="">未填写</option>
            <option value="男">男</option>
            <option value="女">女</option>
            <option value="保密">保密</option>
          </select>
        </label>
        <label>
          <span>学校</span>
          <input v-model.trim="editForm.university" placeholder="学校名称">
        </label>
        <label>
          <span>邮箱</span>
          <input v-model.trim="editForm.email" placeholder="example@email.com">
        </label>
        <label>
          <span>专业</span>
          <input v-model.trim="editForm.major" placeholder="专业名称">
        </label>
        <div class="actions full-row">
          <button type="submit">保存修改</button>
          <button type="button" class="secondary" @click="cancelEdit">取消</button>
        </div>
      </form>

      <div v-else class="actions">
        <button type="button" @click="startEdit">修改信息</button>
        <button type="button" class="secondary" @click="router.push('/chatWindow')">返回对话</button>
      </div>
    </div>
  </section>
</template>

<style scoped>
.profile-page {
  min-height: calc(100vh - 80px);
  padding: 32px;
  background: #f5f7fb;
}

.profile-card {
  max-width: 820px;
  margin: 0 auto;
  padding: 28px;
  border: 1px solid #dbe3ef;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 14px 36px rgba(15, 23, 42, 0.08);
}

header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-bottom: 22px;
  border-bottom: 1px solid #e5eaf1;
}

.avatar-picker {
  display: grid;
  gap: 8px;
  justify-items: center;
  color: #2563eb;
  cursor: pointer;
  font-weight: 700;
}

.avatar-picker img {
  width: 96px;
  height: 96px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #38bdf8;
}

.avatar-picker input {
  display: none;
}

.eyebrow {
  color: #38bdf8;
  font-size: 13px;
  font-weight: 700;
}

h1 {
  margin: 4px 0 8px;
  color: #0f172a;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin: 24px 0;
}

.info-grid div {
  padding: 14px;
  border-radius: 8px;
  background: #f8fafc;
}

.info-grid span {
  display: block;
  margin-bottom: 6px;
  color: #64748b;
  font-size: 13px;
}

.info-grid strong {
  color: #111827;
}

button {
  padding: 10px 16px;
  border: none;
  border-radius: 5px;
  background: #0f172a;
  color: #fff;
  cursor: pointer;
  font-weight: 700;
}

button.secondary {
  background: #e5e7eb;
  color: #111827;
}

.actions {
  display: flex;
  gap: 10px;
}

.edit-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  margin: 24px 0 0;
}

.edit-form label {
  display: grid;
  gap: 6px;
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
}

.edit-form input,
.edit-form select {
  width: 100%;
  padding: 10px 11px;
  border: 1px solid #cbd5e1;
  border-radius: 5px;
  color: #111827;
  font-size: 14px;
  outline: none;
}

.edit-form input:focus,
.edit-form select:focus {
  border-color: #38bdf8;
}

.full-row {
  grid-column: 1 / -1;
}

@media (max-width: 640px) {
  header,
  .info-grid,
  .edit-form {
    grid-template-columns: 1fr;
  }

  header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
