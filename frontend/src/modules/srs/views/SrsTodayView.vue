<template>
  <div class="srs-page">
    <h2 class="page-title">艾宾浩斯 · 今日待复习</h2>
    <p class="hint">基于 SRS 间隔：1 / 2 / 4 / 7 / 15 / 30 … 天</p>
    <p v-if="loading" class="muted">加载中…</p>
    <p v-else-if="error" class="err">{{ error }}</p>
    <div v-else-if="items.length === 0" class="muted">今日暂无待复习词条</div>
    <ul v-else class="card-list">
      <li v-for="it in items" :key="it.id" class="card">
        <span class="w">{{ it.word }}</span>
        <span class="d">下次：{{ it.nextReviewDate }}</span>
        <button type="button" class="btn-ok" @click="review(it, true)">记住了</button>
        <button type="button" class="btn-bad" @click="review(it, false)">需加强</button>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchSrsToday, postSrsReview } from '../api.js'

const router = useRouter()
const loading = ref(true)
const error = ref('')
const items = ref([])

function resolveUserId() {
  try {
    const s = localStorage.getItem('userInfo')
    if (!s) return null
    return JSON.parse(s).id
  } catch {
    return null
  }
}

async function load() {
  const uid = resolveUserId()
  if (!uid) {
    router.push('/login')
    return
  }
  loading.value = true
  error.value = ''
  try {
    const res = await fetchSrsToday(uid)
    items.value = res.data || []
  } catch (e) {
    error.value = e.message || '加载失败'
  } finally {
    loading.value = false
  }
}

async function review(it, correct) {
  const uid = resolveUserId()
  if (!uid) return
  try {
    await postSrsReview(uid, it.word, correct)
    await load()
  } catch (e) {
    error.value = e.message || '提交失败'
  }
}

onMounted(load)
</script>

<style scoped>
.srs-page {
  max-width: 720px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  margin: 0 0 8px;
  font-size: 1.5rem;
  color: var(--text-light);
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.hint,
.muted {
  color: var(--text-muted);
  font-size: 0.9rem;
}
.err {
  color: #E57373;
}
.card-list {
  list-style: none;
  padding: 0;
  margin: 16px 0 0;
}
.card {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px 20px;
  margin-bottom: 12px;
  border-radius: 20px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  transition: all 0.3s ease-in-out;
}
.card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(255,127,80,0.15);
  border-color: rgba(255,127,80,0.3);
}
.w {
  font-weight: 600;
  color: var(--text-light);
  min-width: 100px;
  font-family: 'VAG Rounded', 'Comic Sans MS', 'Arial Rounded MT Bold', sans-serif;
}
.d {
  flex: 1;
  color: var(--text-muted);
  font-size: 0.85rem;
}
.btn-ok,
.btn-bad {
  padding: 8px 16px;
  border-radius: 20px;
  border: none;
  cursor: pointer;
  font-size: 0.85rem;
  transition: all 0.3s ease-in-out;
  font-weight: 500;
}
.btn-ok {
  background: var(--alert-success-bg);
  color: #4CAF50;
}
.btn-ok:hover {
  background: #90EE90;
  color: white;
  transform: scale(1.05);
}
.btn-bad {
  background: var(--alert-error-bg);
  color: #E57373;
}
.btn-bad:hover {
  background: #FFB6C1;
  color: white;
  transform: scale(1.05);
}
</style>
