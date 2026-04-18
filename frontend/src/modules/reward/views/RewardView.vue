<template>
  <div class="rewards-page">
    <div class="cute-bg-decorations">
      <span class="deco-item" style="top: 10%; left: 5%;">🌟</span>
      <span class="deco-item" style="top: 15%; right: 8%;">⭐</span>
      <span class="deco-item" style="bottom: 20%; left: 10%;">✨</span>
      <span class="deco-item" style="bottom: 15%; right: 12%;">🎁</span>
      <span class="deco-item" style="top: 40%; left: 3%;">🏆</span>
      <span class="deco-item" style="top: 45%; right: 5%;">🎉</span>
    </div>

    <div class="page-header">
      <h1 class="page-title">🎁 学习奖励中心</h1>
      <p class="page-subtitle">你的每一次学习都会获得奖励哦！</p>
    </div>

    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="error" class="error-container">
      <div class="error-icon">😢</div>
      <p>{{ error }}</p>
      <button @click="loadData" class="retry-btn">重试</button>
    </div>

    <div v-else class="rewards-content">
      <!-- 积分卡片 -->
      <div class="points-card">
        <div class="points-header">
          <span class="points-emoji">🎯</span>
          <h2 class="points-title">我的积分</h2>
        </div>
        <div class="points-display">
          <span class="points-number">{{ points }}</span>
          <span class="points-unit">分</span>
        </div>
        <div class="points-info">
          <p>继续努力，获得更多积分吧！💪</p>
        </div>
      </div>

      <!-- 奖励规则 -->
      <div class="rules-card">
        <h3 class="rules-title">📋 获得奖励的方式</h3>
        <div class="rules-list">
          <div class="rule-item">
            <span class="rule-icon">🔍</span>
            <div class="rule-content">
              <h4>查询单词</h4>
              <p>每次查询音标 +10 积分</p>
            </div>
            <span class="rule-points">+10</span>
          </div>
          <div class="rule-item">
            <span class="rule-icon">🔊</span>
            <div class="rule-content">
              <h4>发音练习</h4>
              <p>完成一次发音练习 +20 积分</p>
            </div>
            <span class="rule-points">+20</span>
          </div>
          <div class="rule-item">
            <span class="rule-icon">⭐</span>
            <div class="rule-content">
              <h4>收藏单词</h4>
              <p>收藏一个新单词 +5 积分</p>
            </div>
            <span class="rule-points">+5</span>
          </div>
          <div class="rule-item">
            <span class="rule-icon">📚</span>
            <div class="rule-content">
              <h4>绘本学习</h4>
              <p>完成一本绘本 +50 积分</p>
            </div>
            <span class="rule-points">+50</span>
          </div>
        </div>
      </div>

      <!-- 最近奖励流水 -->
      <div class="ledger-card">
        <h3 class="ledger-title">📊 最近奖励记录</h3>
        <div v-if="ledger.length === 0" class="empty-ledger">
          <div class="empty-icon">🎈</div>
          <p>还没有奖励记录哦，快去学习吧！</p>
        </div>
        <ul v-else class="ledger-list">
          <li v-for="(row, idx) in ledger" :key="idx" class="ledger-item">
            <div class="ledger-left">
              <span class="ledger-event-type">{{ getEventIcon(row.eventType) }}</span>
              <div class="ledger-info">
                <span class="ledger-event">{{ getEventName(row.eventType) }}</span>
                <span class="ledger-time">{{ formatTime(row.createdAt) }}</span>
              </div>
            </div>
            <span class="ledger-points">+{{ row.points }} 🌟</span>
          </li>
        </ul>
      </div>

      <!-- 积分排行榜 -->
      <div class="leaderboard-card">
        <h3 class="leaderboard-title">🏆 积分排行榜</h3>
        
        <!-- 我的排名 -->
        <div v-if="myRank" class="my-rank-badge">
          <span class="rank-icon">⭐</span>
          <span class="rank-text">我的排名：第 <strong>{{ myRank }}</strong> 名</span>
        </div>
        
        <div v-if="leaderboardLoading" class="loading-small">
          <div class="loading-spinner small"></div>
          <span>加载排行榜...</span>
        </div>
        
        <div v-else-if="leaderboardError" class="error-small">
          {{ leaderboardError }}
        </div>
        
        <ul v-else class="leaderboard-list">
          <li v-for="(user, idx) in leaderboard" :key="user.userId || idx" 
              class="leaderboard-item"
              :class="{ 'is-me': user.userId === currentUserId, 'top-three': idx < 3 }">
            <div class="rank-number" :class="'rank-' + (idx + 1)">
              {{ idx + 1 }}
            </div>
            <div class="user-avatar">
              {{ getUserAvatar(idx) }}
            </div>
            <div class="user-info">
              <span class="username" :class="{ 'current-user': user.userId === currentUserId }">
                {{ user.username }}{{ user.userId === currentUserId ? ' (我)' : '' }}
              </span>
            </div>
            <div class="user-points">
              <span class="points-value">{{ formatNumber(user.points) }}</span>
              <span class="points-label">分</span>
            </div>
          </li>
        </ul>
        
        <p v-if="!leaderboardLoading && leaderboard.length === 0" class="empty-leaderboard">
          🎈 暂无排行数据
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchRewardBalance, fetchRewardLedger, fetchRewardLeaderboard } from '../api.js'

const router = useRouter()
const loading = ref(true)
const error = ref('')
const points = ref(0)
const ledger = ref([])
const currentUserId = ref(null)

// 排行榜数据
const leaderboard = ref([])
const myRank = ref(null)
const leaderboardLoading = ref(false)
const leaderboardError = ref('')

onMounted(async () => {
  await loadData()
  await loadLeaderboard()
})

async function loadData() {
  loading.value = true
  error.value = ''
  
  let uid = null
  try {
    const s = localStorage.getItem('userInfo')
    if (s) {
      const userInfo = JSON.parse(s)
      uid = userInfo.id
      currentUserId.value = uid
    }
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
}

async function loadLeaderboard() {
  leaderboardLoading.value = true
  leaderboardError.value = ''
  
  try {
    const res = await fetchRewardLeaderboard(currentUserId.value, 20)
    leaderboard.value = res.leaderboard || []
    myRank.value = res.userRank || null
  } catch (e) {
    console.error('加载排行榜失败:', e)
    leaderboardError.value = '加载失败，请稍后重试'
  } finally {
    leaderboardLoading.value = false
  }
}

function formatTime(ts) {
  if (!ts) return '-'
  const d = new Date(ts)
  if (Number.isNaN(d.getTime())) return String(ts)
  return d.toLocaleString('zh-CN', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function getEventIcon(eventType) {
  const icons = {
    'query': '🔍',
    'pronunciation': '🔊',
    'favorite': '⭐',
    'picture_book': '📚',
    'daily_login': '📅',
    'srs_review': '🔄',
    'batch_import': '📁',
    'default': '🎁'
  }
  return icons[eventType] || icons.default
}

function getEventName(eventType) {
  const names = {
    'query': '查询单词',
    'pronunciation': '发音练习',
    'favorite': '收藏单词',
    'picture_book': '绘本学习',
    'daily_login': '每日登录',
    'srs_review': '复习单词',
    'batch_import': '批量导入',
    'default': '其他奖励'
  }
  return names[eventType] || names.default
}

function getUserAvatar(idx) {
  const avatars = ['🥇', '🥈', '🥉', '🎯', '⭐', '🌟', '💫', '✨', '🔥', '💪']
  if (idx < avatars.length) return avatars[idx]
  return '👤'
}

function formatNumber(num) {
  if (num === null || num === undefined) return '0'
  return Number(num).toLocaleString()
}
</script>

<style scoped>
.rewards-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 32px 24px;
  position: relative;
  min-height: calc(100vh - 200px);
}

.cute-bg-decorations {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.deco-item {
  position: absolute;
  font-size: 28px;
  opacity: 0.6;
  animation: floatDeco 3s ease-in-out infinite;
}

.deco-item:nth-child(odd) { animation-delay: 0.5s; }
.deco-item:nth-child(even) { animation-delay: 1s; }

@keyframes floatDeco {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-12px) rotate(8deg); }
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
  position: relative;
  z-index: 1;
}

.page-title {
  font-size: 36px;
  font-weight: 800;
  color: #333;
  margin-bottom: 12px;
  background: linear-gradient(135deg, #FF7F50, #FFB65F, #FFD700);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 16px;
  color: #666;
}

.loading-container,
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  gap: 16px;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid rgba(255,127,80,0.2);
  border-top-color: #FF7F50;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-icon {
  font-size: 48px;
}

.retry-btn {
  padding: 10px 28px;
  border-radius: 20px;
  border: none;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.retry-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(255,127,80,0.3);
}

.rewards-content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 积分卡片 */
.points-card {
  background: linear-gradient(135deg, #FFE066 0%, #FFD700 50%, #FFC000 100%);
  border-radius: 24px;
  padding: 32px;
  box-shadow: 
    0 8px 24px rgba(255,215,0,0.25),
    inset 0 -4px 12px rgba(0,0,0,0.08),
    inset 0 4px 12px rgba(255,255,255,0.35);
  text-align: center;
  position: relative;
  overflow: hidden;
}

.points-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(255,255,255,0.3), transparent 70%);
  border-radius: 50%;
}

.points-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 16px;
}

.points-emoji {
  font-size: 28px;
}

.points-title {
  font-size: 22px;
  font-weight: 700;
  color: #8B4513;
  margin: 0;
}

.points-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 6px;
  margin-bottom: 12px;
}

.points-number {
  font-size: 64px;
  font-weight: 900;
  color: #8B4513;
  line-height: 1;
  animation: numberPulse 2s ease-in-out infinite;
}

.points-unit {
  font-size: 24px;
  font-weight: 600;
  color: #A0522D;
}

@keyframes numberPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.03); }
}

.points-info p {
  color: #8B6914;
  font-size: 14px;
  margin: 0;
  font-weight: 500;
}

/* 奖励规则卡片 */
.rules-card {
  background: var(--card-bg, #fff);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid rgba(255,140,105,0.15);
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
}

.rules-title {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rule-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: linear-gradient(135deg, #FFF9F5, #FFF5F7);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.rule-item:hover {
  transform: translateX(6px);
  box-shadow: 0 4px 12px rgba(255,140,105,0.12);
}

.rule-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.rule-content {
  flex: 1;
}

.rule-content h4 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
}

.rule-content p {
  font-size: 13px;
  color: #888;
  margin: 0;
}

.rule-points {
  font-size: 18px;
  font-weight: 700;
  color: #4CAF50;
  background: rgba(76,175,80,0.1);
  padding: 6px 14px;
  border-radius: 20px;
  flex-shrink: 0;
}

/* 流水记录卡片 */
.ledger-card {
  background: var(--card-bg, #fff);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid rgba(255,140,105,0.15);
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
}

.ledger-title {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.empty-ledger {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.ledger-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ledger-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  background: linear-gradient(135deg, #FFF9F5, #FFF);
  border-radius: 14px;
  border: 1px solid rgba(255,140,105,0.1);
  transition: all 0.3s ease;
}

.ledger-item:hover {
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(255,140,105,0.1);
}

.ledger-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ledger-event-type {
  font-size: 26px;
  flex-shrink: 0;
}

.ledger-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ledger-event {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.ledger-time {
  font-size: 12px;
  color: #999;
}

.ledger-points {
  font-size: 16px;
  font-weight: 700;
  color: #4CAF50;
  flex-shrink: 0;
}

/* 积分排行榜 */
.leaderboard-card {
  background: var(--card-bg, #fff);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid rgba(255,215,0,0.25);
  box-shadow: 0 6px 20px rgba(255,215,0,0.12);
}

.leaderboard-title {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  background: linear-gradient(135deg, #FFD700, #FFA500);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.my-rank-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #FFF9E6, #FFE066);
  border-radius: 20px;
  margin-bottom: 16px;
  font-size: 15px;
  color: #8B4513;
  box-shadow: 0 3px 10px rgba(255,215,0,0.2);
}

.rank-icon {
  font-size: 20px;
}

.rank-text strong {
  font-size: 18px;
  color: #D2691E;
}

.loading-small,
.error-small {
  text-align: center;
  padding: 24px;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.loading-spinner.small {
  width: 28px;
  height: 28px;
  border-width: 3px;
}

.leaderboard-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.leaderboard-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  background: linear-gradient(135deg, #FFFEF5, #FFF);
  border-radius: 14px;
  border: 1px solid rgba(255,140,105,0.08);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.leaderboard-item:hover {
  transform: translateX(4px) scale(1.01);
  box-shadow: 0 4px 14px rgba(255,215,0,0.18);
}

.leaderboard-item.is-me {
  background: linear-gradient(135deg, #FFE066, #FFD70033);
  border-color: rgba(255,215,0,0.35);
  box-shadow: 0 3px 12px rgba(255,215,0,0.22);
}

.leaderboard-item.top-three {
  background: linear-gradient(135deg, #FFF9E6, #FFFEF5);
}

.rank-number {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 16px;
  background: #F0F0F0;
  color: #666;
  flex-shrink: 0;
}

.rank-number.rank-1 {
  background: linear-gradient(135deg, #FFD700, #FFC000);
  color: white;
  box-shadow: 0 3px 10px rgba(255,215,0,0.4);
  animation: goldShine 2s ease-in-out infinite;
}

.rank-number.rank-2 {
  background: linear-gradient(135deg, #C0C0C0, #A8A8A8);
  color: white;
  box-shadow: 0 3px 10px rgba(192,192,192,0.4);
}

.rank-number.rank-3 {
  background: linear-gradient(135deg, #CD7F32, #B8860B);
  color: white;
  box-shadow: 0 3px 10px rgba(205,127,50,0.4);
}

@keyframes goldShine {
  0%, 100% { 
    transform: scale(1); 
    box-shadow: 0 3px 10px rgba(255,215,0,0.4); 
  }
  50% { 
    transform: scale(1.08); 
    box-shadow: 0 5px 16px rgba(255,215,0,0.6); 
  }
}

.user-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  background: linear-gradient(135deg, #F8F8F8, #EEE);
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}

.user-info {
  flex: 1;
  min-width: 0;
}

.username {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.username.current-user {
  color: #D2691E;
  font-weight: 700;
}

.user-points {
  display: flex;
  align-items: baseline;
  gap: 3px;
  flex-shrink: 0;
}

.points-value {
  font-size: 19px;
  font-weight: 800;
  color: #FF8C00;
}

.points-label {
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

.empty-leaderboard {
  text-align: center;
  padding: 30px 20px;
  color: #999;
  font-size: 15px;
}

@media (max-width: 768px) {
  .rewards-page {
    padding: 20px 16px;
  }

  .page-title {
    font-size: 28px;
  }

  .points-number {
    font-size: 48px;
  }

  .rules-card,
  .ledger-card {
    padding: 20px;
  }

  .rule-item {
    flex-wrap: wrap;
    gap: 12px;
  }

  .rule-points {
    order: -1;
    width: 100%;
    text-align: center;
  }

  .leaderboard-card,
  .ledger-card,
  .rules-card {
    padding: 20px;
  }

  .leaderboard-item {
    padding: 12px 14px;
    gap: 10px;
  }

  .rank-number {
    width: 30px;
    height: 30px;
    font-size: 14px;
  }

  .user-avatar {
    width: 36px;
    height: 36px;
    font-size: 22px;
  }

  .points-value {
    font-size: 16px;
  }

  .my-rank-badge {
    padding: 8px 16px;
    font-size: 13px;
  }
}
</style>
