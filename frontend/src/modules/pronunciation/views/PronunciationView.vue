<template>
  <div class="pron-page">
    <h2 class="page-title">发音检验（MVP）</h2>
    <p class="muted">提交异步评分任务，展示准确率 / 流利度 / 完整度（当前为占位算法）</p>

    <label class="lbl">参考文本</label>
    <input v-model="referenceText" class="inp" placeholder="例如：Hello world" />

    <button type="button" class="primary" :disabled="busy" @click="submit">
      {{ busy ? '提交中…' : '提交评分任务' }}
    </button>

    <p v-if="jobId" class="job">任务 ID：{{ jobId }}</p>
    <button v-if="jobId" type="button" class="secondary" :disabled="busy" @click="poll">刷新结果</button>

    <div v-if="job" class="result">
      <p>状态：<strong>{{ job.status }}</strong></p>
      <p v-if="job.accuracy != null">准确率：{{ job.accuracy }}%</p>
      <p v-if="job.fluency != null">流利度：{{ job.fluency }}%</p>
      <p v-if="job.completeness != null">完整度：{{ job.completeness }}%</p>
      <p v-if="job.errorMessage" class="err">{{ job.errorMessage }}</p>
    </div>
    <p v-if="error" class="err">{{ error }}</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { submitPronunciationJob, getPronunciationJob } from '../api.js'

const referenceText = ref('Hello world')
const busy = ref(false)
const error = ref('')
const jobId = ref('')
const job = ref(null)

function resolveUserId() {
  try {
    const s = localStorage.getItem('userInfo')
    if (!s) return null
    return JSON.parse(s).id
  } catch {
    return null
  }
}

async function submit() {
  busy.value = true
  error.value = ''
  job.value = null
  try {
    const uid = resolveUserId()
    const res = await submitPronunciationJob(uid, referenceText.value.trim())
    jobId.value = res.jobId || ''
    if (!jobId.value) {
      error.value = '未返回任务 ID'
    } else {
      await poll()
    }
  } catch (e) {
    error.value = e.message || '提交失败'
  } finally {
    busy.value = false
  }
}

async function poll() {
  if (!jobId.value) return
  busy.value = true
  try {
    job.value = await getPronunciationJob(jobId.value)
  } catch (e) {
    error.value = e.message || '查询失败'
  } finally {
    busy.value = false
  }
}
</script>

<style scoped>
.pron-page {
  max-width: 560px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  margin: 0 0 8px;
  color: var(--text-light);
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.muted {
  color: var(--text-muted);
  font-size: 0.9rem;
  margin-bottom: 16px;
}
.lbl {
  display: block;
  margin-bottom: 6px;
  color: var(--text-muted);
  font-size: 0.85rem;
}
.inp {
  width: 100%;
  padding: 12px 16px;
  border-radius: 16px;
  border: 1px solid var(--border-color);
  background: var(--input-bg);
  color: var(--text-light);
  margin-bottom: 12px;
  box-sizing: border-box;
  transition: all 0.3s ease-in-out;
}
.inp:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(255,127,80,0.15);
}
.primary,
.secondary {
  padding: 10px 20px;
  border-radius: 24px;
  border: none;
  cursor: pointer;
  margin-right: 8px;
  margin-top: 8px;
  font-weight: 500;
  transition: all 0.3s ease-in-out;
}
.primary {
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  color: white;
}
.primary:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(255,127,80,0.3);
}
.secondary {
  background: var(--card-bg);
  color: var(--text-light);
  border: 2px solid var(--border-color);
}
.secondary:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: scale(1.05);
}
.job {
  margin-top: 16px;
  color: var(--text-muted);
  font-size: 0.9rem;
}
.result {
  margin-top: 20px;
  padding: 20px;
  border-radius: 20px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  color: var(--text-light);
}
.err {
  color: #E57373;
  margin-top: 12px;
}
</style>
