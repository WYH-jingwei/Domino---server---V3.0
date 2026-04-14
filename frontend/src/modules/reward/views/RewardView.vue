<template>
  <div class="reward-page">
    <h2 class="page-title">学习奖励</h2>
    <p v-if="loading" class="muted">加载中…</p>
    <p v-else-if="error" class="err">{{ error }}</p>
    <div v-else class="card">
      <p class="points">当前积分：<strong>{{ points }}</strong></p>
      <p class="muted">徽章等功能可后续扩展</p>
      <h3 class="sub">最近奖励流水</h3>
      <div v-if="ledger.length === 0" class="muted">暂无流水</div>
      <ul v-else class="ledger">
        <li v-for="(row, idx) in ledger" :key="idx" class="ledger-item">
          <span class="evt">{{ row.eventType }}</span>
          <span class="pt">+{{ row.points }}</span>
          <span class="tm">{{ fmt(row.createdAt) }}</span>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchRewardBalance, fetchRewardLedger } from '../api.js'

const router = useRouter()
const loading = ref(true)
const error = ref('')
const points = ref(0)
const ledger = ref([])

onMounted(async () => {
  let uid = null
  try {
    const s = localStorage.getItem('userInfo')
    if (s) uid = JSON.parse(s).id
  } catch {
    uid = null
  }
  if (!uid) {
    router.push('/login')
    return
  }
  try {
    const res = await fetchRewardBalance(uid)
    points.value = res.points ?? 0
    const l = await fetchRewardLedger(uid, 20)
    ledger.value = l.data || []
  } catch (e) {
    error.value = e.message || '加载失败'
  } finally {
    loading.value = false
  }
})

function fmt(ts) {
  if (!ts) return '-'
  const d = new Date(ts)
  if (Number.isNaN(d.getTime())) return String(ts)
  return d.toLocaleString()
}
</script>

<style scoped>
.reward-page {
  max-width: 480px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  color: var(--text-light);
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.muted {
  color: var(--text-muted);
}
.err {
  color: #E57373;
}
.card {
  margin-top: 16px;
  padding: 24px;
  border-radius: 20px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
}
.points {
  font-size: 1.2rem;
  color: var(--primary-color);
  font-weight: 700;
}
.sub {
  margin-top: 16px;
  font-size: 1rem;
  color: var(--text-light);
}
.ledger {
  margin: 8px 0 0;
  padding: 0;
  list-style: none;
}
.ledger-item {
  display: grid;
  grid-template-columns: 1fr auto auto;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid var(--border-color);
}
.evt { color: var(--text-light); }
.pt { color: #4CAF50; font-weight: 600; }
.tm { color: var(--text-muted); font-size: 0.85rem; }
</style>
