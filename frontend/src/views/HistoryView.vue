<template>
  <div class="history-container">
    <h2 class="page-title">搜索历史记录</h2>
    <p class="page-subtitle">查看和管理您的查询历史，快速重新查询之前的内容</p>

    <div class="history-header">
      <div class="history-stats">
        <span class="stat-item">总记录: {{ history.length }}</span>
        <span class="stat-item">最近更新: {{ lastUpdated }}</span>
      </div>
      <button
          class="floating-btn btn-secondary"
          @click="clearAllHistory"
          :disabled="history.length === 0 || loading"
      >
        清空所有历史
      </button>
    </div>

    <div v-if="history.length > 0" class="history-list tech-card">
      <div
          v-for="(item, index) in history"
          :key="index"
          class="history-item"
          @mouseenter="selectedIndex = index"
          @mouseleave="selectedIndex = null"
      >
        <div class="history-content"
             @click="requeryFromHistory(item)"
             title="点击重新查询"
        >
          <div class="history-text">{{ item.originalText }}</div>
          <div class="history-meta">
            <span class="history-time">{{ formatTime(item.timestamp) }}</span>
            <span class="history-date">{{ formatDate(item.timestamp) }}</span>
          </div>
        </div> <!-- 修复：补充history-content闭合标签 -->
        <div
            class="history-actions"
            :class="{ 'visible': selectedIndex === index }"
        >
          <button
              class="action-btn"
              @click.stop="requeryFromHistory(item)"
              title="重新查询"
          >
            🔍
          </button>
          <button
              class="action-btn"
              @click.stop="copyFromHistory(item)"
              title="复制到剪贴板"
          >
            📋
          </button>
          <button
              class="action-btn delete-btn"
              @click.stop="removeHistoryItem(index)"
              title="删除"
          >
            🗑️
          </button>
        </div> <!-- 修复：补充history-actions闭合标签 -->
      </div> <!-- 修复：补充history-item闭合标签 -->
    </div> <!-- 修复：补充history-list闭合标签 -->

    <div v-else-if="!loading" class="empty-history">
      <div class="empty-icon">📜</div>
      <h3 class="empty-title">暂无历史记录</h3>
      <p class="empty-text">您的搜索历史将在这里显示，开始查询单词吧！</p>
      <router-link to="/query" class="floating-btn btn-primary">
        立即开始查询
      </router-link>
    </div>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p class="loading-text">加载历史记录中...</p>
    </div>

    <div v-if="successMessage" class="success-message">
      {{ successMessage }}
    </div> <!-- 修复：补充success-message闭合标签 -->
  </div>
</template>

<script>
import request from '../utils/request'

export default {
  name: 'HistoryView',
  data() {
    return {
      history: [],
      loading: false,
      selectedIndex: null,
      successMessage: '',
      userInfo: null
    }
  },
  computed: {
    lastUpdated() {
      if (this.history.length === 0) {
        return '暂无'
      }
      const latest = this.history.reduce((latest, item) =>
          item.timestamp > latest.timestamp ? item : latest
      )
      return this.formatDateTime(latest.timestamp)
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadHistory()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        try {
          this.userInfo = JSON.parse(userInfoStr)
        } catch (e) {
          console.error('加载用户信息失败:', e)
        }
      }
    },
    async loadHistory() {
      if (!this.userInfo) {
        this.loading = false
        return
      }
      
      this.loading = true
      try {
        // 从后端API获取历史记录
        const response = await request.get('/queries/history', {
          params: { 
            userId: this.userInfo.id,
            pageNum: 1,
            pageSize: 20 
          }
        })
        if (response.success) {
          // 将后端返回的queryTime转换为timestamp格式，确保排序正确
          this.history = response.data.map(item => ({
            ...item,
            timestamp: new Date(item.queryTime).getTime()
          })).sort((a, b) => b.timestamp - a.timestamp)
        } else {
          console.error('加载历史记录失败:', response.message)
          this.history = []
        }
      } catch (e) {
        console.error('加载历史记录失败:', e)
        this.history = []
      } finally {
        this.loading = false
      }
    },

    async clearAllHistory() {
      if (!this.userInfo) return
      
      if (confirm('确定要清空所有历史记录吗？此操作不可撤销。')) {
        this.loading = true
        try {
          await request.delete('/queries/history', {
            params: { userId: this.userInfo.id }
          })
          this.history = []
          this.showSuccessMessage('历史记录已清空')
        } catch (e) {
          console.error('清空历史记录失败:', e)
        } finally {
          this.loading = false
        }
      }
    },

    async removeHistoryItem(index) {
      if (!this.userInfo) return
      
      try {
        const item = this.history[index]
        await request.delete('/queries/history/item', {
          params: { 
            userId: this.userInfo.id, 
            historyId: item.id 
          }
        })
        this.history.splice(index, 1)
        this.showSuccessMessage('记录已删除')
      } catch (e) {
        console.error('删除历史记录失败:', e)
      }
    },

    requery(text) {
      // Hash模式下使用完整URL传递参数
      window.location.href = window.location.origin + window.location.pathname + '#/query?text=' + encodeURIComponent(text);
    },
    
    // 点击历史记录项时的处理
    requeryFromHistory(item) {
      // 使用原始查询文本进行重新查询
      const queryText = item.originalText;
      this.requery(queryText);
    },

    copyToClipboard(text) {
      navigator.clipboard.writeText(text).then(() => {
        this.showSuccessMessage('已复制到剪贴板')
      }).catch(err => {
        console.error('复制失败:', err)
      })
    },
    
    // 从历史记录复制文本
    copyFromHistory(item) {
      // 使用原始查询文本进行复制
      const copyText = item.originalText;
      this.copyToClipboard(copyText);
    },

    formatDate(timestamp) {
      const date = new Date(timestamp)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
      })
    },

    formatTime(timestamp) {
      const date = new Date(timestamp)
      return date.toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    formatDateTime(timestamp) {
      return this.formatDate(timestamp) + ' ' + this.formatTime(timestamp)
    },

    showSuccessMessage(message) {
      this.successMessage = message
      setTimeout(() => {
        this.successMessage = ''
      }, 3000)
    }
  }
}
</script>

<style scoped>
.history-container {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.page-title {
  font-size: 36px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 10px;
  color: var(--text-light);
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: 16px;
  text-align: center;
  color: var(--text-muted);
  margin-bottom: 40px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.history-stats {
  display: flex;
  gap: 24px;
  color: var(--text-muted);
}

.stat-item {
  font-size: 14px;
}

.history-list {
  padding: 0;
  border-radius: 20px;
  overflow: hidden;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
  transition: all 0.3s ease-in-out;
  position: relative;
}

.history-item:last-child {
  border-bottom: none;
}

.history-item:hover {
  background: #FFF5EE;
}

.history-content {
  flex: 1;
  cursor: pointer;
}

.history-text {
  font-size: 16px;
  color: var(--text-light);
  margin-bottom: 8px;
  font-weight: 500;
  word-break: break-word;
}

.history-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--text-muted);
}

.history-actions {
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s ease;
  position: absolute;
  right: 24px;
}

.history-actions.visible {
  opacity: 1;
}

.action-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid var(--border-color);
  background: var(--card-bg);
  color: var(--text-light);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease-in-out;
  font-size: 14px;
}

.action-btn:hover {
  background: var(--primary-light);
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: scale(1.1);
}

.delete-btn:hover {
  background: var(--alert-error-bg);
  border-color: #FFB6C1;
  color: #E57373;
}

.empty-history {
  text-align: center;
  padding: 80px 20px;
  max-width: 500px;
  margin: 0 auto;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-light);
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: var(--text-muted);
  margin-bottom: 32px;
  line-height: 1.5;
}

.loading-state {
  text-align: center;
  padding: 80px 20px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255,127,80,0.3);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  color: var(--text-muted);
  font-size: 16px;
}

.success-message {
  position: fixed;
  top: 20px;
  right: 20px;
  background: var(--alert-success-bg);
  border: 1px solid var(--accent-color);
  border-radius: 16px;
  padding: 16px 24px;
  color: #4CAF50;
  font-size: 14px;
  z-index: 1000;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@media (max-width: 640px) {
  .history-header {
    flex-direction: column;
    align-items: stretch;
  }

  .history-stats {
    justify-content: center;
    gap: 16px;
  }

  .history-actions {
    position: static;
    opacity: 1;
    margin-left: 16px;
  }

  .history-item {
    flex-wrap: wrap;
    gap: 12px;
  }

  .history-content {
    width: calc(100% - 120px);
  }
}

@media (max-width: 480px) {
  .history-container {
    padding: 10px;
  }

  .page-title {
    font-size: 28px;
  }

  .history-item {
    padding: 16px 16px;
  }

  .success-message {
    right: 10px;
    left: 10px;
    font-size: 14px;
  }
}
</style>