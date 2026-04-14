<template>
  <div class="phonetic-container">
    <h2 class="page-title">音标查询系统</h2>
    <p class="page-subtitle">输入单词或文本，快速获取标准音标和发音指导</p>
    
    <div class="search-section tech-card">
      <textarea
        v-model="inputText"
        class="tech-textarea"
        placeholder="在此输入单词或文本段落..."
        rows="4"
        spellcheck="false"
      ></textarea>
      
      <div class="search-controls">
        <button
          class="floating-btn btn-primary"
          @click="handleSearch"
          :disabled="loading || !inputText.trim()"
        >
          <span v-if="!loading">查询音标</span>
          <span v-else class="loading"></span>
        </button>
        <button
          class="floating-btn btn-secondary"
          @click="clearInput"
          :disabled="loading || !inputText.trim()"
        >
          清空
        </button>
      </div>
    </div>
    
    <div v-if="error" class="error-message">
      {{ error }}
    </div>
    
    <div v-if="searchHistory.length > 0" class="history-section">
      <h3 class="section-title">最近查询 <button class="clear-history" @click="clearHistory">清空</button></h3>
      <div class="history-tags">
        <span
          v-for="(item, index) in searchHistory"
          :key="index"
          class="history-tag"
          @click="searchFromHistory(item)"
        >
          {{ item }}
        </span>
      </div>
    </div>
    
    <div v-if="results.length > 0" class="results-section">
      <h3 class="section-title">查询结果 <span class="result-count">({{ results.length }})</span></h3>
      <div class="results-grid">
        <div
          v-for="(result, index) in results"
          :key="index"
          class="result-card tech-card"
        >
          <div class="word-header">
            <h4 class="word-text">{{ result.word }}</h4>
            <button
              class="floating-btn btn-icon"
              @click="playSound(result.word)"
              title="播放发音"
            >
              <span class="sound-icon">▶</span>
            </button>
            <button
              class="floating-btn btn-icon"
              @click="toggleFavorite(result.word)"
              :class="{ active: isFavorite(result.word) }"
              title="收藏"
            >
              <span class="favorite-icon">★</span>
            </button>
          </div>
          <div class="phonetic-info">
            <div class="phonetic-type">美式音标:</div>
            <div class="phonetic-text">/{{ result.usPhonetic }}/</div>
          </div>
          <div class="phonetic-info">
            <div class="phonetic-type">英式音标:</div>
            <div class="phonetic-text">/{{ result.ukPhonetic }}/</div>
          </div>
          <div v-if="result.example" class="example-text">
            <strong>例句: </strong>{{ result.example }}
          </div>
        </div>
      </div>
    </div>
    
    <div v-if="inputText.trim() && results.length === 0 && !loading" class="no-results">
      <p class="no-results-text">暂无查询结果，请尝试其他单词或文本</p>
    </div>
  </div>
</template>

<script>
import request from '../utils/request'

export default {
  name: 'PhoneticSearchView',
  data() {
    return {
      inputText: '',
      results: [],
      searchHistory: [],
      loading: false,
      error: '',
      favorites: [],
      userInfo: null
    }
  },
  async mounted() {
    await this.loadUserInfo()
    await this.loadFavorites()
    await this.loadSearchHistory()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        try {
          this.userInfo = JSON.parse(userInfoStr)
          console.log('用户信息加载成功:', this.userInfo)
        } catch (e) {
          console.error('加载用户信息失败:', e)
          // 清除损坏的用户信息
          localStorage.removeItem('userInfo')
          localStorage.removeItem('token')
        }
      } else {
        console.log('未找到用户信息，用户未登录')
      }
    },
    async handleSearch() {
      if (!this.inputText.trim()) {
        this.error = '请输入要查询的单词或文本'
        return
      }
      
      this.loading = true
      this.error = ''
      
      try {
        // 保存到前端搜索历史
        this.addToSearchHistory(this.inputText.trim())
        
        const queryText = this.inputText.trim()
        
        console.log('开始查询:', queryText)
        console.log('用户信息:', this.userInfo)
        console.log('用户ID:', this.userInfo ? this.userInfo.id : '未登录')
        
        // 如果用户未登录，只查询音标不保存到后端
        if (!this.userInfo || !this.userInfo.id) {
          console.log('用户未登录，只查询不保存历史')
          // 调用API但不传递userId，这样后端不会保存到历史记录
          const response = await request.post('/queries', 
            { text: queryText }
          )
          
          console.log('查询响应:', response)
          
          // 处理后端响应
          if (response.success) {
            this.results = response.data
          } else {
            this.error = response.message || '查询失败'
            this.results = []
          }
        } else {
          console.log('用户已登录，保存历史记录到后端')
          console.log('发送请求:', {
            url: '/queries',
            method: 'POST',
            data: { text: queryText },
            params: { userId: this.userInfo.id }
          })
          
          // 调用真实API并传递userId
          const response = await request.post('/queries', 
            { text: queryText },
            { params: { userId: this.userInfo.id } }
          )
          
          console.log('查询响应:', response)
          
          // 处理后端响应
          if (response.success) {
            this.results = response.data
            console.log('查询结果:', this.results)
          } else {
            this.error = response.message || '查询失败'
            this.results = []
            console.error('查询失败:', response.message)
          }
        }
      } catch (err) {
        this.error = '查询失败，请稍后重试'
        console.error('查询错误:', err)
        console.error('错误详情:', JSON.stringify(err.response, null, 2))
      } finally {
        this.loading = false
      }
    },
    
    clearInput() {
      this.inputText = ''
      this.results = []
      this.error = ''
    },
    
    playSound(word) {
      // 模拟播放发音
      console.log(`播放 ${word} 的发音`)
      // 实际项目中可以使用Web Speech API或音频文件
      const utterance = new SpeechSynthesisUtterance(word)
      utterance.lang = 'en-US'
      window.speechSynthesis.speak(utterance)
    },
    
    async toggleFavorite(word) {
      if (!this.userInfo) {
        this.error = '请先登录'
        return
      }
      
      try {
        const result = this.results.find(item => item.word === word)
        if (!result) return
        
        console.log('用户ID:', this.userInfo.id)
        
        if (this.isFavorite(word)) {
          // 取消收藏
          const response = await request.delete('/queries/favorite', {
            params: { userId: this.userInfo.id, word: word }
          })
          console.log('取消收藏响应:', response)
          
          if (response.success) {
            this.favorites = this.favorites.filter(item => item !== word)
          } else {
            this.error = response.message || '取消收藏失败'
          }
        } else {
          // 添加收藏
          const phoneticData = JSON.stringify({
            usPhonetic: result.usPhonetic,
            ukPhonetic: result.ukPhonetic,
            example: result.example
          })
          
          console.log('添加收藏请求数据:', { 
            word: word, 
            phoneticData: phoneticData,
            category: '默认', 
            remark: '' 
          })
          
          const response = await request.post('/queries/favorite', 
            { word: word, phoneticData: phoneticData, category: '默认', remark: '' },
            { params: { userId: this.userInfo.id } }
          )
          
          console.log('添加收藏响应:', response)
          
          if (response.success) {
            this.favorites.push(word)
          } else {
            this.error = response.message || '收藏失败'
          }
        }
      } catch (err) {
        this.error = '收藏操作失败'
        console.error('收藏错误:', err)
        console.error('错误详情:', JSON.stringify(err.response, null, 2))
        
        // 检查是否是外键约束错误（用户不存在）
        if (err.response?.data?.message?.includes('FOREIGN KEY') || err.response?.data?.message?.includes('外键')) {
          // 清除无效的用户信息并跳转到登录页
          localStorage.removeItem('userInfo')
          localStorage.removeItem('token')
          this.$router.push('/login')
        }
      }
    },
    
    isFavorite(word) {
      return this.favorites.includes(word)
    },
    
    async loadFavorites() {
      if (!this.userInfo) return
      
      try {
        console.log('加载收藏 - 用户ID:', this.userInfo.id)
        
        const response = await request.get('/queries/favorites', {
          params: { 
            userId: this.userInfo.id,
            pageNum: 1,
            pageSize: 100 // 加载足够多的收藏
          }
        })
        
        console.log('加载收藏响应:', response)
        
        if (response.success) {
          this.favorites = response.data.map(item => item.word)
          console.log('收藏列表:', this.favorites)
        } else {
          console.error('加载收藏失败:', response.message)
          this.favorites = []
        }
      } catch (err) {
        console.error('加载收藏失败:', err)
        console.error('错误详情:', JSON.stringify(err.response, null, 2))
        this.favorites = []
      }
    },
    
    addToSearchHistory(text) {
      // 移除重复项
      this.searchHistory = this.searchHistory.filter(item => item !== text)
      // 添加到开头
      this.searchHistory.unshift(text)
      // 限制历史记录数量
      if (this.searchHistory.length > 10) {
        this.searchHistory = this.searchHistory.slice(0, 10)
      }
      this.saveSearchHistory()
    },
    
    async loadSearchHistory() {
      console.log('开始加载搜索历史...')
      
      // 如果用户已登录，从后端加载历史记录
      if (this.userInfo && this.userInfo.id) {
        try {
          console.log('从后端加载历史记录 - 用户ID:', this.userInfo.id)
          
          const response = await request.get('/queries/history', {
            params: { 
              userId: this.userInfo.id, 
              pageNum: 1, 
              pageSize: 10 
            }
          })
          
          console.log('后端历史记录响应:', response)
          
          if (response.success) {
        // 从后端数据中提取查询文本，按时间倒序排列
        const historyTexts = response.data
          .map(item => item.originalText)
          .filter(item => item.trim()) // 过滤空字符串
        
        this.searchHistory = historyTexts
        console.log('从后端加载的历史记录:', this.searchHistory)
      }
        } catch (err) {
          console.error('加载后端搜索历史失败:', err)
          // 如果后端加载失败，从localStorage加载
          console.log('回退到从localStorage加载历史记录')
          this.loadLocalSearchHistory()
        }
      } else {
        // 用户未登录，从localStorage加载
        console.log('用户未登录，从localStorage加载历史记录')
        this.loadLocalSearchHistory()
      }
      
      console.log('最终搜索历史列表:', this.searchHistory)
    },
    
    loadLocalSearchHistory() {
      const saved = localStorage.getItem('searchHistory')
      if (saved) {
        try {
          this.searchHistory = JSON.parse(saved)
        } catch (e) {
          console.error('加载本地搜索历史失败:', e)
        }
      }
    },
    
    saveSearchHistory() {
      localStorage.setItem('searchHistory', JSON.stringify(this.searchHistory))
    },
    
    clearHistory() {
      this.searchHistory = []
      this.saveSearchHistory()
    },
    
    searchFromHistory(text) {
      this.inputText = text
      this.handleSearch()
    }
  }
}
</script>

<style scoped>
.phonetic-container {
  padding: 20px;
  max-width: 1200px;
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

.search-section {
  margin-bottom: 30px;
  padding: 30px;
}

.tech-textarea {
  width: 100%;
  background: var(--input-bg);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 16px;
  font-size: 16px;
  color: var(--text-light);
  resize: vertical;
  min-height: 100px;
  transition: all 0.3s ease-in-out;
  font-family: inherit;
}

.tech-textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(255,127,80,0.15);
}

.search-controls {
  display: flex;
  gap: 16px;
  margin-top: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-light);
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.clear-history {
  font-size: 14px;
  color: var(--primary-color);
  background: none;
  border: none;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 20px;
  transition: all 0.3s ease-in-out;
}

.clear-history:hover {
  background: var(--primary-light);
  transform: scale(1.05);
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.history-tag {
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 20px;
  padding: 8px 16px;
  font-size: 14px;
  color: var(--text-muted);
  cursor: pointer;
  transition: all 0.3s ease-in-out;
}

.history-tag:hover {
  background: var(--primary-light);
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: scale(1.05);
}

.results-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.result-card {
  padding: 24px;
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  transition: all 0.3s ease-in-out;
}

.result-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(255,127,80,0.15);
  border-color: rgba(255,127,80,0.3);
}

.result-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(to bottom, #FF7F50, #FFB65F);
}

.word-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.word-text {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-light);
  margin: 0;
  font-family: 'VAG Rounded', 'Comic Sans MS', 'Arial Rounded MT Bold', sans-serif;
}

.phonetic-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.phonetic-type {
  font-size: 14px;
  color: var(--text-muted);
  min-width: 60px;
}

.phonetic-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--secondary-color);
  font-family: 'VAG Rounded', 'Comic Sans MS', 'Arial Rounded MT Bold', monospace;
}

.example-text {
  font-size: 14px;
  color: var(--text-muted);
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
  line-height: 1.5;
}

.btn-icon {
  width: 36px;
  height: 36px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease-in-out;
}

.btn-icon:hover {
  transform: scale(1.1);
}

.sound-icon,
.favorite-icon {
  font-size: 14px;
}

.btn-icon.active {
  color: #FFD700;
  border-color: #FFD700;
}

.error-message {
  background: var(--alert-error-bg);
  border: 1px solid #FFB6C1;
  border-radius: 16px;
  padding: 16px;
  color: #E57373;
  margin-bottom: 20px;
  text-align: center;
}

.no-results {
  text-align: center;
  padding: 60px 20px;
}

.no-results-text {
  color: var(--text-muted);
  font-size: 16px;
}

.result-count {
  font-size: 14px;
  font-weight: 400;
  color: var(--text-muted);
}

.history-section,
.results-section {
  margin-top: 40px;
}

@media (max-width: 768px) {
  .search-controls {
    flex-direction: column;
  }

  .results-grid {
    grid-template-columns: 1fr;
  }

  .word-header {
    flex-wrap: wrap;
    gap: 10px;
  }
}

@media (max-width: 480px) {
  .phonetic-container {
    padding: 10px;
  }

  .page-title {
    font-size: 28px;
  }

  .search-section {
    padding: 20px;
  }
}
</style>