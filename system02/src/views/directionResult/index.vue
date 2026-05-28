<script setup>
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

const router = useRouter();
const resultRef = ref(null);
const result = ref(JSON.parse(sessionStorage.getItem('directionResult') || 'null'));

const sortedResults = computed(() => {
  const probabilities = result.value?.probabilities || {};
  return Object.entries(probabilities)
    .map(([name, value]) => ({ name, percent: Math.round(Number(value) * 100) }))
    .sort((a, b) => b.percent - a.percent);
});

function exitResult() {
  sessionStorage.removeItem('directionResult');
  sessionStorage.removeItem('directionConversation');
  router.push('/chatWindow');
}

function saveScreenshot() {
  if (!result.value) {
    return;
  }
  const width = 900;
  const height = 620;
  const canvas = document.createElement('canvas');
  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  ctx.fillStyle = '#f8fafc';
  ctx.fillRect(0, 0, width, height);
  ctx.fillStyle = '#ffffff';
  ctx.strokeStyle = '#dbe3ef';
  ctx.lineWidth = 2;
  roundRect(ctx, 48, 42, width - 96, height - 84, 12);
  ctx.fill();
  ctx.stroke();

  ctx.fillStyle = '#0f172a';
  ctx.font = 'bold 30px Microsoft YaHei, Arial';
  ctx.fillText('适合方向判断结果', 86, 100);
  ctx.font = '15px Microsoft YaHei, Arial';
  ctx.fillStyle = '#64748b';
  ctx.fillText(`记录编号：${result.value.resultId || '-'}`, 86, 130);

  let y = 180;
  sortedResults.value.slice(0, 8).forEach((item, index) => {
    ctx.fillStyle = '#1f2937';
    ctx.font = 'bold 18px Microsoft YaHei, Arial';
    ctx.fillText(`${index + 1}. ${item.name}`, 86, y);
    ctx.fillStyle = '#38bdf8';
    ctx.fillRect(320, y - 16, Math.max(4, item.percent * 4), 14);
    ctx.fillStyle = '#0f172a';
    ctx.font = '16px Microsoft YaHei, Arial';
    ctx.fillText(`${item.percent}%`, 740, y);
    y += 42;
  });

  ctx.fillStyle = '#334155';
  ctx.font = '16px Microsoft YaHei, Arial';
  drawWrappedText(ctx, `依据：${result.value.reason || '暂无'}`, 86, y + 18, 720, 26);

  const link = document.createElement('a');
  link.download = `direction-result-${result.value.resultId || Date.now()}.png`;
  link.href = canvas.toDataURL('image/png');
  link.click();
  ElMessage.success('截图已保存');
}

function roundRect(ctx, x, y, width, height, radius) {
  ctx.beginPath();
  ctx.moveTo(x + radius, y);
  ctx.lineTo(x + width - radius, y);
  ctx.quadraticCurveTo(x + width, y, x + width, y + radius);
  ctx.lineTo(x + width, y + height - radius);
  ctx.quadraticCurveTo(x + width, y + height, x + width - radius, y + height);
  ctx.lineTo(x + radius, y + height);
  ctx.quadraticCurveTo(x, y + height, x, y + height - radius);
  ctx.lineTo(x, y + radius);
  ctx.quadraticCurveTo(x, y, x + radius, y);
  ctx.closePath();
}

function drawWrappedText(ctx, text, x, y, maxWidth, lineHeight) {
  let line = '';
  for (const char of text) {
    const testLine = line + char;
    if (ctx.measureText(testLine).width > maxWidth && line) {
      ctx.fillText(line, x, y);
      line = char;
      y += lineHeight;
    } else {
      line = testLine;
    }
  }
  ctx.fillText(line, x, y);
}
</script>

<template>
  <section class="result-page">
    <div v-if="result" class="result-card" ref="resultRef">
      <header class="result-header">
        <div>
          <p class="eyebrow">Direction Report</p>
          <h1>适合方向判断结果</h1>
          <p>记录编号：{{ result.resultId || '-' }}</p>
        </div>
        <div class="result-actions">
          <button type="button" @click="saveScreenshot">截屏保存</button>
          <button type="button" class="secondary" @click="exitResult">退出界面</button>
        </div>
      </header>

      <div class="result-list">
        <div v-for="item in sortedResults" :key="item.name" class="result-row">
          <span>{{ item.name }}</span>
          <div class="bar"><i :style="{ width: `${item.percent}%` }"></i></div>
          <strong>{{ item.percent }}%</strong>
        </div>
      </div>

      <article class="reason">
        <h2>判断依据</h2>
        <p>{{ result.reason || '暂无判断依据' }}</p>
      </article>
    </div>

    <div v-else class="empty-result">
      <h1>暂无判断结果</h1>
      <button type="button" @click="exitResult">重新开始对话</button>
    </div>
  </section>
</template>

<style scoped>
.result-page {
  min-height: calc(100vh - 80px);
  padding: 28px;
  background: #f5f7fb;
}

.result-card,
.empty-result {
  max-width: 920px;
  margin: 0 auto;
  padding: 28px;
  border: 1px solid #dbe3ef;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 14px 36px rgba(15, 23, 42, 0.08);
}

.result-header {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  border-bottom: 1px solid #e5eaf1;
  padding-bottom: 18px;
}

.eyebrow {
  color: #38bdf8;
  font-size: 13px;
  font-weight: 700;
}

h1 {
  margin: 4px 0 8px;
  color: #0f172a;
  font-size: 28px;
}

.result-actions {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

button {
  padding: 9px 14px;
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

.result-list {
  display: grid;
  gap: 14px;
  margin-top: 24px;
}

.result-row {
  display: grid;
  grid-template-columns: 160px 1fr 56px;
  align-items: center;
  gap: 14px;
}

.bar {
  height: 12px;
  overflow: hidden;
  border-radius: 999px;
  background: #e5eaf1;
}

.bar i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: #38bdf8;
}

.reason {
  margin-top: 26px;
  padding: 18px;
  border-radius: 8px;
  background: #f8fafc;
}

.reason h2 {
  margin-bottom: 8px;
  color: #111827;
  font-size: 18px;
}

.reason p {
  color: #334155;
  line-height: 1.7;
}

@media (max-width: 720px) {
  .result-header,
  .result-actions {
    flex-direction: column;
  }

  .result-row {
    grid-template-columns: 1fr;
    gap: 6px;
  }
}
</style>
