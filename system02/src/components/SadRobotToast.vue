<script setup>
import { onMounted, onUnmounted, ref } from 'vue';
import { onRobotError } from '../utils/robotFeedback';

const visible = ref(false);
const message = ref('接口访问异常');
let timer = null;
let unsubscribe = null;

function show(event) {
  message.value = event.detail?.message || '接口访问异常';
  visible.value = true;
  clearTimeout(timer);
  timer = setTimeout(() => {
    visible.value = false;
  }, 3200);
}

onMounted(() => {
  unsubscribe = onRobotError(show);
});

onUnmounted(() => {
  clearTimeout(timer);
  unsubscribe?.();
});
</script>

<template>
  <transition name="sad-robot">
    <div v-if="visible" class="sad-robot-toast" role="alert">
      <div class="sad-robot-face">
        <span class="sad-eye"></span>
        <span class="sad-eye"></span>
        <span class="sad-mouth"></span>
      </div>
      <div class="sad-robot-copy">
        <strong>机器人有点难过</strong>
        <span>{{ message }}</span>
      </div>
    </div>
  </transition>
</template>

<style scoped>
.sad-robot-toast {
  position: fixed;
  right: 24px;
  top: 24px;
  z-index: 3000;
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: min(340px, calc(100vw - 32px));
  padding: 12px 14px;
  border: 1px solid #fecaca;
  border-radius: 8px;
  background: #fff7f7;
  box-shadow: 0 12px 30px rgba(15, 23, 42, 0.16);
  color: #7f1d1d;
}

.sad-robot-face {
  position: relative;
  flex: 0 0 auto;
  width: 42px;
  height: 36px;
  border: 2px solid #991b1b;
  border-radius: 8px;
  background: #fee2e2;
}

.sad-robot-face::before,
.sad-robot-face::after {
  position: absolute;
  content: '';
  top: -7px;
  width: 2px;
  height: 8px;
  background: #991b1b;
}

.sad-robot-face::before {
  left: 11px;
  transform: rotate(-22deg);
}

.sad-robot-face::after {
  right: 11px;
  transform: rotate(22deg);
}

.sad-eye {
  position: absolute;
  top: 11px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #991b1b;
}

.sad-eye:first-child {
  left: 10px;
}

.sad-eye:nth-child(2) {
  right: 10px;
}

.sad-mouth {
  position: absolute;
  left: 13px;
  bottom: 7px;
  width: 14px;
  height: 8px;
  border-top: 2px solid #991b1b;
  border-radius: 50% 50% 0 0;
}

.sad-robot-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
  font-size: 13px;
  line-height: 1.35;
}

.sad-robot-copy strong {
  font-size: 14px;
}

.sad-robot-copy span {
  word-break: break-word;
}

.sad-robot-enter-active,
.sad-robot-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.sad-robot-enter-from,
.sad-robot-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
</style>
