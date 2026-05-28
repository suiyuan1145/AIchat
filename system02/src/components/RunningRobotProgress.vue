<script setup>
defineProps({
  current: {
    type: Number,
    required: true
  },
  total: {
    type: Number,
    required: true
  },
  percent: {
    type: Number,
    required: true
  }
});
</script>

<template>
  <div class="robot-progress" aria-label="对话进度">
    <div class="robot-runner" :style="{ left: `calc(${percent}% - 18px)` }">
      <div class="robot-head">
        <span class="eye"></span>
        <span class="eye"></span>
      </div>
      <div class="robot-body"></div>
      <span class="leg leg-left"></span>
      <span class="leg leg-right"></span>
    </div>
    <div class="robot-track">
      <div class="robot-track-fill" :style="{ width: `${percent}%` }"></div>
    </div>
    <div class="robot-progress-label">{{ current }}/{{ total }}</div>
  </div>
</template>

<style scoped>
.robot-progress {
  position: absolute;
  top: 47px;
  right: 14px;
  left: 14px;
  padding: 30px 10px 8px;
  border: 1px solid #d7dce2;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.robot-runner {
  position: absolute;
  top: 5px;
  width: 36px;
  height: 29px;
  transition: left 0.25s ease;
  animation: robot-bob 0.55s infinite ease-in-out;
}

.robot-head {
  position: absolute;
  left: 8px;
  top: 0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  width: 20px;
  height: 15px;
  border: 2px solid #334155;
  border-radius: 5px;
  background: #e0f2fe;
}

.eye {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: #0f172a;
}

.robot-body {
  position: absolute;
  left: 10px;
  top: 17px;
  width: 16px;
  height: 9px;
  border-radius: 4px;
  background: #38bdf8;
}

.leg {
  position: absolute;
  bottom: 0;
  width: 12px;
  height: 3px;
  border-radius: 999px;
  background: #334155;
  transform-origin: 2px 50%;
}

.leg-left {
  left: 8px;
  animation: leg-left 0.45s infinite ease-in-out;
}

.leg-right {
  right: 8px;
  animation: leg-right 0.45s infinite ease-in-out;
}

.robot-track {
  height: 7px;
  overflow: hidden;
  border-radius: 999px;
  background: #dfe5ec;
}

.robot-track-fill {
  height: 100%;
  border-radius: 999px;
  background: #38bdf8;
  transition: width 0.25s ease;
}

.robot-progress-label {
  margin-top: 5px;
  color: #4d5865;
  font-size: 12px;
  text-align: right;
}

@keyframes robot-bob {
  50% {
    transform: translateY(-3px);
  }
}

@keyframes leg-left {
  50% {
    transform: rotate(28deg) translateX(2px);
  }
}

@keyframes leg-right {
  50% {
    transform: rotate(-28deg) translateX(-2px);
  }
}
</style>
