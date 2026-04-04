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
  color: var(--text-light, #e8f4ff);
}
.muted {
  color: var(--text-muted, #8aa4c0);
  font-size: 0.9rem;
  margin-bottom: 16px;
}
.lbl {
  display: block;
  margin-bottom: 6px;
  color: var(--text-muted, #8aa4c0);
  font-size: 0.85rem;
}
.inp {
  width: 100%;
  padding: 10px 12px;
  border-radius: 8px;
  border: 1px solid rgba(0, 180, 255, 0.3);
  background: rgba(10, 25, 41, 0.8);
  color: var(--text-light, #fff);
  margin-bottom: 12px;
  box-sizing: border-box;
}
.primary,
.secondary {
  padding: 8px 16px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  margin-right: 8px;
  margin-top: 8px;
}
.primary {
  background: linear-gradient(90deg, #00b4ff, #7c3aed);
  color: #fff;
}
.secondary {
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-light, #fff);
}
.job {
  margin-top: 16px;
  color: var(--text-muted, #8aa4c0);
  font-size: 0.9rem;
}
.result {
  margin-top: 20px;
  padding: 16px;
  border-radius: 10px;
  background: rgba(15, 40, 65, 0.6);
  border: 1px solid rgba(0, 180, 255, 0.2);
  color: var(--text-light, #e8f4ff);
}
.err {
  color: #f87171;
  margin-top: 12px;
}
</style>
