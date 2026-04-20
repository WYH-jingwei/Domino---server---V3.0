<template>
  <div class="favorites-container">
    <h2 class="page-title">我的收藏</h2>
    <p class="page-subtitle">查看和管理您收藏的单词，方便后续复习和学习</p>

    <div class="favorites-header">
      <div class="favorites-stats">
        <span class="stat-item">已收藏: {{ favorites.length }}</span>
        <span class="stat-item">上次更新: {{ lastUpdated }}</span>
      </div>
      <button
          class="floating-btn btn-secondary"
          @click="exportFavorites"
          :disabled="favorites.length === 0"
      >
        导出收藏
      </button>
    </div>

    <div v-if="favorites.length > 0" class="favorites-list">
      <div
          v-for="(item, index) in favorites"
          :key="index"
          class="favorite-row tech-card"
          role="article"
          :aria-label="'收藏单词: ' + item.word"
      >
        <!-- 左侧：图标与单词 -->
        <div class="row-left" @click.stop="toggleDefinition(index)" title="点击展开/收起释义">
          <div class="word-icon">📚</div>
          <div class="word-info">
            <div class="word-header">
                <span class="word-text">{{ item.word }}</span>
                <div class="phonetics-display">
                    <span class="word-phonetic" v-if="getUsPhonetic(item)">US /{{ getUsPhonetic(item) }}/</span>
                    <span class="word-phonetic" v-if="getUkPhonetic(item)">UK /{{ getUkPhonetic(item) }}/</span>
                    <span class="word-phonetic" v-if="!getUsPhonetic(item) && !getUkPhonetic(item) && getPhonetic(item)">/{{ getPhonetic(item) }}/</span>
                </div>
            </div>
            
            <!-- 释义展示区域 -->
            <div class="word-definitions" v-if="showDefinitions[index]">
                <div class="def-en" v-if="getEnDefinition(item)">
                    <span class="def-label">EN:</span> {{ getEnDefinition(item) }}
                </div>
                <div class="def-zh" v-if="getZhDefinition(item)">
                    <span class="def-label">CN:</span> {{ getZhDefinition(item) }}
                </div>
                <div v-if="!getEnDefinition(item) && !getZhDefinition(item)" class="def-placeholder">
                    暂无释义
                </div>
            </div>
            <div class="word-definition-preview" v-else>
               {{ getZhDefinition(item) || getEnDefinition(item) || '点击查看释义...' }}
            </div>
          </div>
        </div>

        <!-- 右侧：操作区域 -->
        <div class="row-right">
          <div class="action-group">
            <button
                class="icon-btn"
                @click.stop="requery(item.word)"
                title="跳转详情页"
                :aria-label="'查看 ' + item.word + ' 的详细信息'"
            >
              🔍
            </button>
            
            <!-- 美式发音按钮 -->
            <button
                v-if="getUsAudio(item)"
                class="icon-btn"
                @click.stop="playSound(getUsAudio(item))"
                title="播放美式发音"
                :aria-label="'播放 ' + item.word + ' 的美式发音'"
            >
              🇺🇸
            </button>
            
            <!-- 英式发音按钮 -->
            <button
                v-if="getUkAudio(item)"
                class="icon-btn"
                @click.stop="playSound(getUkAudio(item))"
                title="播放英式发音"
                :aria-label="'播放 ' + item.word + ' 的英式发音'"
            >
              🇬🇧
            </button>

            <!-- 兼容旧数据或TTS -->
            <button
                v-if="!getUsAudio(item) && !getUkAudio(item)"
                class="icon-btn"
                @click.stop="playGeneralSound(item)"
                title="播放发音"
                :aria-label="'播放 ' + item.word + ' 的发音'"
            >
              ▶
            </button>

            <button
                class="icon-btn"
                @click.stop="copyWord(item.word)"
                title="复制单词"
                :aria-label="'复制 ' + item.word"
            >
              📋
            </button>
            <div class="divider"></div>
            <button
                class="icon-btn delete-btn"
                @click.stop="removeFavorite(index)"
                title="取消收藏"
                :aria-label="'取消收藏 ' + item.word"
            >
              ★
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="empty-favorites">
      <div class="empty-icon">★</div>
      <h3 class="empty-title">暂无收藏单词</h3>
      <p class="empty-text">在查询单词时点击星标按钮，将单词添加到收藏夹中。</p>
      <router-link to="/query" class="floating-btn btn-primary">
        去查询单词
      </router-link>
    </div>

    <div v-if="successMessage" class="success-message">
      {{ successMessage }}
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'FavoritesView',
  data() {
    return {
      favorites: [],
      showDefinitions: [], // 控制每个条目的释义展开状态
      successMessage: '',
      error: '',
      userInfo: null
    }
  },
  computed: {
    lastUpdated() {
      if (this.favorites.length === 0) {
        return '暂无'
      }
      const lastUpdatedTime = new Date()
      return lastUpdatedTime.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
  },
  async mounted() {
    await this.loadUserInfo()
    await this.loadFavorites()
  },
  methods: {
    loadUserInfo() {
      try {
        const userInfoStr = localStorage.getItem('userInfo')
        if (userInfoStr) {
          this.userInfo = JSON.parse(userInfoStr)
        }
      } catch (e) {
        console.error('加载用户信息失败:', e)
      }
    },
    
    async loadFavorites() {
      try {
        this.error = ''
        if (!this.userInfo?.id) {
          this.error = '用户未登录，无法加载收藏'
          return
        }
        
        const response = await request.get('/queries/favorites', {
          params: { 
            userId: this.userInfo.id,
            pageNum: 1,
            pageSize: 20
          }
        })
        
        if (response.success) {
          // 保存完整的对象，不仅仅是word字符串
          this.favorites = response.data
          this.showDefinitions = new Array(this.favorites.length).fill(false)
        } else {
          this.error = response.message || '加载收藏失败'
          this.favorites = []
        }
      } catch (e) {
        console.error('加载收藏失败:', e)
        const errorMsg = e.response?.data?.message || e.message || '';
        if (errorMsg.includes('Referential integrity') || errorMsg.includes('FOREIGN KEY') || errorMsg.includes('constraint violation')) {
           localStorage.removeItem('userInfo');
           localStorage.removeItem('token');
           this.$router.push('/login');
           return;
        }
        this.error = '网络错误，无法加载收藏'
        this.favorites = []
      }
    },
    
    // 解析 phoneticData JSON
    parsePhoneticData(item) {
        if (!item.phoneticData) return {};
        try {
            return JSON.parse(item.phoneticData);
        } catch (e) {
            return {};
        }
    },

    getPhonetic(item) {
        const data = this.parsePhoneticData(item);
        return data.phonetic || data.usPhonetic || data.ukPhonetic || '';
    },
    
    getUsPhonetic(item) {
        return this.parsePhoneticData(item).usPhonetic || '';
    },
    
    getUkPhonetic(item) {
        return this.parsePhoneticData(item).ukPhonetic || '';
    },

    getEnDefinition(item) {
        const data = this.parsePhoneticData(item);
        return data.enDefinition || data.definition || '';
    },

    getZhDefinition(item) {
        const data = this.parsePhoneticData(item);
        return data.zhDefinition || '';
    },

    getAudioUrl(item) {
        const data = this.parsePhoneticData(item);
        return data.audioUrl || '';
    },
    
    getUsAudio(item) {
        return this.parsePhoneticData(item).usAudio || '';
    },
    
    getUkAudio(item) {
        return this.parsePhoneticData(item).ukAudio || '';
    },
    
    toggleDefinition(index) {
        this.showDefinitions[index] = !this.showDefinitions[index];
    },

    async removeFavorite(index) {
      const item = this.favorites[index]
      if (confirm(`确定要取消收藏 "${item.word}" 吗？`)) {
        try {
          this.error = ''
          if (!this.userInfo?.id) return
          
          const response = await request.delete('/queries/favorite', {
            params: { 
              userId: this.userInfo.id, 
              word: item.word 
            }
          })
          
          if (response.success) {
            this.favorites.splice(index, 1)
            this.showDefinitions.splice(index, 1)
            this.showSuccessMessage(`已取消收藏 ${item.word}`)
          } else {
            this.error = response.message || '取消收藏失败'
          }
        } catch (e) {
          console.error('取消收藏失败:', e)
          this.error = '网络错误，取消收藏失败'
        }
      }
    },
    
    requery(word) {
      // 使用正确的路由路径 /query（不是 /search）
      window.location.href = window.location.origin + window.location.pathname + '#/query?text=' + encodeURIComponent(word)
    },
    
    playSound(url) {
      if (url) {
          new Audio(url).play().catch(e => console.error(e));
      }
    },
    
    // TTS 朗读
    speakText(text, type) {
      if (!window.speechSynthesis) {
        console.warn('浏览器不支持语音合成');
        return;
      }
      
      const utterance = new SpeechSynthesisUtterance(text);
      // 尝试设置口音
      if (type === 'UK') {
        utterance.lang = 'en-GB';
      } else {
        utterance.lang = 'en-US';
      }
      
      window.speechSynthesis.speak(utterance);
    },
    
    playGeneralSound(item) {
        const url = this.getAudioUrl(item);
        if (url) {
            new Audio(url).play().catch(e => console.error(e));
        } else {
             // Fallback to TTS
            this.speakText(item.word, 'US');
        }
    },
    
    copyWord(word) {
      navigator.clipboard.writeText(word).then(() => {
        this.showSuccessMessage(`${word} 已复制到剪贴板`)
      }).catch(err => {
        console.error('复制失败:', err)
      })
    },
    
    async exportFavorites() {
      if (!this.userInfo?.id) {
        this.error = '请先登录'
        return
      }
      try {
        const token = localStorage.getItem('token')
        const res = await fetch(
          `/api/files/export/csv?userId=${this.userInfo.id}&scope=favorites`,
          { headers: token ? { Authorization: `Bearer ${token}` } : {} }
        )
        if (!res.ok) {
          this.error = '导出失败，请确认已登录且账号有效'
          return
        }
        const blob = await res.blob()
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `wordbook-favorites-${new Date().toISOString().split('T')[0]}.csv`
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(url)
        this.showSuccessMessage('已导出 CSV（单词/音标/释义/时间）')
      } catch (e) {
        console.error(e)
        this.error = '导出请求失败'
      }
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
.favorites-container {
  padding: 20px;
  max-width: 1000px;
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

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.favorites-stats {
  display: flex;
  gap: 24px;
  color: var(--text-muted);
  font-size: 14px;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.favorite-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 16px 24px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  transition: all 0.3s ease-in-out;
  position: relative;
  overflow: hidden;
  flex-wrap: wrap;
  gap: 16px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
}

.favorite-row:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(255,127,80,0.15);
  border-color: rgba(255,127,80,0.3);
}

.favorite-row::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(to bottom, #FF7F50, #FFB65F);
  opacity: 0.7;
}

.favorite-row:hover::before {
  opacity: 1;
}

.row-left {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  flex: 1;
  min-width: 200px;
  cursor: pointer;
}

.word-icon {
  font-size: 24px;
  opacity: 0.8;
  margin-top: 4px;
}

.word-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.word-header {
    display: flex;
    align-items: baseline;
    gap: 10px;
    flex-wrap: wrap;
}

.word-text {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-light);
  font-family: 'VAG Rounded', 'Comic Sans MS', 'Arial Rounded MT Bold', sans-serif;
}

.phonetics-display {
    display: flex;
    gap: 10px;
}

.word-phonetic {
    font-family: 'VAG Rounded', 'Comic Sans MS', 'Arial Rounded MT Bold', monospace;
    color: var(--secondary-color);
    font-size: 14px;
}

.word-definitions {
    display: flex;
    flex-direction: column;
    gap: 4px;
    animation: fadeIn 0.3s ease;
}

.def-en, .def-zh {
    font-size: 14px;
    color: var(--text-light);
    line-height: 1.4;
}

.def-label {
    font-weight: bold;
    color: var(--primary-color);
    margin-right: 4px;
    font-size: 12px;
}

.def-placeholder {
    font-style: italic;
    color: var(--text-muted);
    font-size: 13px;
}

.word-definition-preview {
  font-size: 14px;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 500px;
}

.row-right {
  display: flex;
  align-items: center;
  height: 100%;
  padding-top: 4px;
}

.action-group {
  display: flex;
  align-items: center;
  gap: 12px;
  background: var(--input-bg);
  padding: 6px 12px;
  border-radius: 30px;
  border: 1px solid var(--border-color);
}

.divider {
  width: 1px;
  height: 16px;
  background: var(--border-color);
  margin: 0 4px;
}

.icon-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: none;
  background: transparent;
  color: var(--text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 16px;
}

.icon-btn:hover {
  background: var(--primary-light);
  color: var(--primary-color);
  transform: scale(1.1);
}

.delete-btn {
  color: #E57373;
}

.delete-btn:hover {
  background: var(--alert-error-bg);
  color: #E57373;
}

.empty-favorites {
  text-align: center;
  padding: 80px 20px;
  max-width: 500px;
  margin: 0 auto;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  opacity: 0.5;
  color: #FFD700;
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
  from { transform: translateX(100%); opacity: 0; }
  to { transform: translateX(0); opacity: 1; }
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(-5px); }
    to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 640px) {
  .favorite-row {
    flex-direction: column;
    align-items: flex-start;
    padding: 16px;
    border-radius: 16px;
  }
  
  .row-left {
    width: 100%;
    margin-bottom: 12px;
  }
  
  .word-definition-preview {
    white-space: normal;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
  
  .row-right {
    width: 100%;
    justify-content: flex-end;
  }
  
  .action-group {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
