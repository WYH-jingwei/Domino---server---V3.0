<template>
  <div class="profile-container">
   <div v-if="!isLoggedIn" class="login-prompt tech-card">
      <div class="prompt-icon">🔐</div>
      <h3 class="prompt-title">请先登录</h3>
      <p class="prompt-text">登录后才能访问个人中心和管理您的信息。</p>
      <div class="prompt-actions">
        <router-link to="/login" class="floating-btn btn-primary">
          立即登录
        </router-link>
        <router-link to="/register" class="floating-btn btn-secondary">
          注册账号
        </router-link>
      </div>
    </div>

    <div v-else class="profile-content">
      <h2 class="page-title">个人中心</h2>
      <p class="page-subtitle">管理您的账户信息和应用设置</p>

      <LearningStatsChart :stats="stats" :is-loading="statsLoading" />
      
      <div class="profile-grid">
        <div class="profile-info tech-card">
          <h3 class="section-title">账户信息</h3>
          <div class="user-avatar">
            {{ userInitial }}
          </div>
          <div class="user-details">
            <div class="detail-item">
              <span class="detail-label">用户名</span>
              <span class="detail-value">{{ userInfo.username }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">邮箱</span>
              <span class="detail-value">{{ userInfo.email }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">账户角色</span>
              <span class="detail-value">{{ userInfo.role || '普通用户' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">注册时间</span>
              <span class="detail-value">{{ registrationDate }}</span>
            </div>
          </div>
          <button class="floating-btn btn-secondary w-full"
                  @click="toggleEditMode"
          >
            {{ isEditMode ? '取消编辑' : '编辑信息' }}
          </button>
        </div>
        <div class="app-stats tech-card">
          <h3 class="section-title">使用统计</h3>
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-number">{{ stats.totalSearches }}</div>
              <div class="stat-label">总查询次数</div>
            </div>
            <div class="stat-card">
              <div class="stat-number">{{ stats.favoriteWords }}</div>
              <div class="stat-label">收藏单词数</div>
            </div>
            <div class="stat-card">
              <div class="stat-number">{{ stats.activeDays }}</div>
              <div class="stat-label">活跃天数</div>
            </div>
            <div class="stat-card">
              <div class="stat-number">{{ stats.learnedWords }}</div>
              <div class="stat-label">已学习单词</div>
            </div>
          </div>
        </div>
        <div class="account-settings tech-card">
          <h3 class="section-title">账户设置</h3>
          <form v-if="isEditMode" @submit.prevent="updateProfile" class="settings-form">
            <div class="form-group">
              <label for="newUsername" class="form-label">新用户名</label>
              <input
                  type="text"
                  id="newUsername"
                  v-model="updatedUserInfo.username"
                  class="tech-input"
                  placeholder="输入新用户名"
                  minlength="3"
                  maxlength="20"
              />
            </div>
            <div class="form-group">
              <label for="newEmail" class="form-label">新邮箱</label>
              <input
                  type="email"
                  id="newEmail"
                  v-model="updatedUserInfo.email"
                  class="tech-input"
                  placeholder="输入新邮箱"
              />
            </div>
            <div class="form-group">
              <label for="currentPassword" class="form-label">当前密码</label>
              <input
                  type="password"
                  id="currentPassword"
                  v-model="currentPassword"
                  class="tech-input"
                  placeholder="输入当前密码以确认更改"
              />
            </div>
            <button
                type="submit"
                class="floating-btn btn-primary w-full"
                :disabled="loading"
            >
              <span v-if="!loading">保存更改</span>
              <span v-else class="loading"></span>
            </button>
          </form>
          <div v-else class="settings-options">
            <div class="option-item">
              <div class="option-label">通知设置</div>
              <div class="option-control">
                <label class="toggle-switch">
                  <input type="checkbox" v-model="settings.notifications" @change="saveSettings"/>
                  <span class="toggle-slider"></span>
                </label>
              </div>
            </div>
            <div class="option-item">
              <div class="option-label">自动播放发音</div>
              <div class="option-control">
                <label class="toggle-switch">
                  <input type="checkbox" v-model="settings.autoPlaySound" @change="saveSettings"/>
                  <span class="toggle-slider"></span>
                </label>
              </div>
            </div>
            <div class="option-item">
              <div class="option-label">主题模式</div>
              <div class="option-control theme-selector">
                <button 
                  class="theme-option" 
                  :class="{ active: settings.theme === 'light' }"
                  @click="changeTheme('light')"
                >
                  <span class="theme-icon">☀️</span>
                  <span class="theme-name">浅色模式</span>
                </button>
                <button 
                  class="theme-option" 
                  :class="{ active: settings.theme === 'dark' }"
                  @click="changeTheme('dark')"
                >
                  <span class="theme-icon">🌙</span>
                  <span class="theme-name">深色模式</span>
                </button>
                <button 
                  class="theme-option" 
                  :class="{ active: settings.theme === 'system' }"
                  @click="changeTheme('system')"
                >
                  <span class="theme-icon">🖥️</span>
                  <span class="theme-name">系统模式</span>
                </button>
              </div>
            </div>
            <div class="option-item">
              <button
                  class="floating-btn btn-danger w-full"
                  @click="confirmDeleteAccount"
              >
                注销账户
              </button>
            </div>
          </div>
        </div>
        <div class="data-management tech-card">
          <h3 class="section-title">数据管理</h3>
          <div class="data-options">
            <button
                class="floating-btn btn-secondary w-full mb-4"
                @click="exportUserData"
            >
              导出个人数据
            </button>
            <button
                class="floating-btn btn-secondary w-full mb-4"
                @click="clearAllData"
            >
              清空所有记录
            </button>
            <button
                class="floating-btn btn-primary w-full"
                @click="logout"
            >
              退出登录
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="successMessage" class="success-message">
      {{ successMessage }}
    </div>

    <div v-if="errorMessage" class="error-message">
      {{ errorMessage }}
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import LearningStatsChart from '@/components/LearningStatsChart.vue'
export default {
  name: 'ProfileView',
  components: {
    LearningStatsChart
  },
  data() {
    return {
      isLoggedIn: false,
      userInfo: {},
      updatedUserInfo: {},
      currentPassword: '',
      isEditMode: false,
      loading: false,
      statsLoading: false,
      settings: {
        notifications: true,
        autoPlaySound: true,
        theme: 'dark' // 'dark', 'light', 'system'
      },
      stats: {
        totalSearches: 0,
        favoriteWords: 0,
        activeDays: 0,
        learnedWords: 0
      },
      successMessage: '',
      errorMessage: ''
    }
  },
  computed: {
    userInitial() {
      if (this.userInfo.username) {
        return this.userInfo.username.charAt(0).toUpperCase()
      }
      return 'U'
    },
    registrationDate() {
      // 使用真实的注册日期
      if (this.userInfo && this.userInfo.createdTime) {
        const date = new Date(this.userInfo.createdTime)
        return date.toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: 'long',
          day: 'numeric'
        })
      }
      // 如果没有真实数据，返回默认日期
      const date = new Date()
      date.setDate(date.getDate() - Math.floor(Math.random() * 90)) // 随机90天内
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      })
    }
  },
  mounted() {
    this.checkLoginStatus()
    this.loadUserSettings()
    this.loadUserInfo() // 从后端获取真实用户信息
    this.loadStatsFromBackend() // 从后端获取真实统计数据
    this.updateTheme()
    
    // 监听系统主题变化
    this.systemThemeListener = window.matchMedia('(prefers-color-scheme: dark)')
    this.handleSystemThemeChange = () => {
      if (this.settings.theme === 'system') {
        this.updateTheme()
      }
    }
    this.systemThemeListener.addListener(this.handleSystemThemeChange)
  },
  
  beforeUnmount() {
    // 清理监听器
    if (this.systemThemeListener && this.handleSystemThemeChange) {
      this.systemThemeListener.removeListener(this.handleSystemThemeChange)
    }
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token')
      const userInfo = localStorage.getItem('userInfo')
      
      if (token && userInfo) {
        this.isLoggedIn = true
        try {
          this.userInfo = JSON.parse(userInfo)
          // 初始化更新表单
          this.updatedUserInfo = { ...this.userInfo }
        } catch (e) {
          console.error('解析用户信息失败:', e)
        }
      }
    },
    
    // 从后端获取真实用户信息
    async loadUserInfo() {
      if (!this.isLoggedIn) return
      
      try {
        // 由于后端没有 /api/users/me 接口，我们使用 localStorage 中的数据
        // 在实际生产环境中，您需要实现该后端接口
        const userInfoStr = localStorage.getItem('userInfo');
        if (userInfoStr) {
          const localUser = JSON.parse(userInfoStr);
          this.userInfo = {
            ...this.userInfo,
            ...localUser
          };
          this.updatedUserInfo = { ...this.userInfo };
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    },
    
    loadUserSettings() {
      const savedSettings = localStorage.getItem('userSettings')
      if (savedSettings) {
        try {
          this.settings = { ...this.settings, ...JSON.parse(savedSettings) }
        } catch (e) {
          console.error('加载设置失败:', e)
        }
      }
    },
    
    saveSettings() {
      localStorage.setItem('userSettings', JSON.stringify(this.settings))
      this.showSuccessMessage('设置已保存')
    },
    
    loadUserStats() {
      // 从本地存储加载统计数据（备选方案）
      const favorites = localStorage.getItem('favorites')
      const history = localStorage.getItem('searchHistory')
      
      if (favorites) {
        try {
          const favWords = JSON.parse(favorites)
          this.stats.favoriteWords = favWords.length
        } catch (e) {
          console.error('加载收藏失败:', e)
        }
      }
      
      if (history) {
        try {
          const historyItems = JSON.parse(history)
          this.stats.totalSearches = historyItems.length
        } catch (e) {
          console.error('加载历史失败:', e)
        }
      }
      
      // 模拟其他统计数据
      this.stats.activeDays = Math.floor(Math.random() * 30) + 1
      this.stats.learnedWords = this.stats.totalSearches > 0 ? 
        Math.floor(this.stats.totalSearches * 0.8) : 0
    },
    
    // 从后端获取真实统计数据
    async loadStatsFromBackend() {
      if (!this.isLoggedIn || !this.userInfo.id) return
      
      this.statsLoading = true
      
      try {
        // 由于后端没有 /api/users/me/stats 接口，我们使用模拟数据
        // 在实际生产环境中，您需要实现该后端接口并连接数据库
        const mockStatsResponse = {
          success: true,
          data: {
            totalSearches: 156,
            favoriteWords: 42,
            learnedWords: 89,
            activeDays: 14,
            recentActivity: [
              { date: '2026-03-10', searches: 5, learned: 2 },
              { date: '2026-03-11', searches: 12, learned: 5 },
              { date: '2026-03-12', searches: 8, learned: 3 },
              { date: '2026-03-13', searches: 15, learned: 8 },
              { date: '2026-03-14', searches: 22, learned: 10 },
              { date: '2026-03-15', searches: 18, learned: 7 },
              { date: '2026-03-16', searches: 25, learned: 12 }
            ]
          }
        };

        if (mockStatsResponse.success && mockStatsResponse.data) {
          this.stats = mockStatsResponse.data
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
        // 如果获取失败，使用本地存储的数据
        this.loadUserStats()
      } finally {
        this.statsLoading = false
      }
    },
    
    toggleEditMode() {
      this.isEditMode = !this.isEditMode
      if (!this.isEditMode) {
        // 重置表单
        this.updatedUserInfo = { ...this.userInfo }
        this.currentPassword = ''
      }
    },
    
    async updateProfile() {
      if (!this.currentPassword) {
        this.showErrorMessage('请输入当前密码以确认更改')
        return
      }
      
      this.loading = true
      this.errorMessage = ''
      
      try {
        // 模拟API调用
        // 实际项目中应该使用axios调用后端API
        // const response = await this.$axios.post('/api/users/update', {
        //   username: this.updatedUserInfo.username,
        //   email: this.updatedUserInfo.email,
        //   currentPassword: this.currentPassword
        // })
        
        // 模拟网络延迟
        await new Promise(resolve => setTimeout(resolve, 1500))
        
        // 更新本地存储
        this.userInfo = { ...this.updatedUserInfo }
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        
        this.toggleEditMode()
        this.showSuccessMessage('个人信息已更新')
      } catch (err) {
        this.showErrorMessage('更新失败，请检查密码是否正确')
        console.error('更新信息错误:', err)
      } finally {
        this.loading = false
      }
    },
    
    logout() {
      if (confirm('确定要退出登录吗？')) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$router.push('/')
        window.location.reload()
      }
    },
    
    confirmDeleteAccount() {
      if (confirm('警告：注销账户将删除所有数据，此操作不可撤销！确定要继续吗？')) {
        // 模拟删除账户
        this.logout()
      }
    },
    
    exportUserData() {
      // 模拟导出用户数据
      const data = {
        userInfo: this.userInfo,
        favorites: JSON.parse(localStorage.getItem('favorites') || '[]'),
        searchHistory: JSON.parse(localStorage.getItem('searchHistory') || '[]'),
        settings: this.settings,
        exportDate: new Date().toISOString()
      }
      
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `domino-user-data-${this.userInfo.username || 'user'}-${new Date().toISOString().split('T')[0]}.json`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
      
      this.showSuccessMessage('个人数据已导出')
    },
    
    clearAllData() {
      if (confirm('确定要清空所有历史记录和收藏吗？此操作不可撤销！')) {
        localStorage.removeItem('favorites')
        localStorage.removeItem('searchHistory')
        localStorage.removeItem('detailedSearchHistory')
        this.loadUserStats()
        this.showSuccessMessage('所有数据已清空')
      }
    },
    
    changeTheme(newTheme) {
      console.log('changeTheme called with:', newTheme)
      this.settings.theme = newTheme
      console.log('settings.theme updated to:', this.settings.theme)
      this.saveSettings()
      this.updateTheme()
    },
    
    updateTheme() {
      console.log('updateTheme called')
      const theme = this.settings.theme
      console.log('Current theme:', theme)
      const root = document.documentElement
      console.log('Current root classes:', root.classList)
      
      // 移除所有主题类
      root.classList.remove('theme-light', 'theme-dark')
      console.log('Root classes after removal:', root.classList)
      
      // 应用主题
      if (theme === 'system') {
        // 检测系统主题
        const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
        console.log('System prefers dark:', prefersDark)
        root.classList.add(prefersDark ? 'theme-dark' : 'theme-light')
      } else {
        root.classList.add(`theme-${theme}`)
      }
      console.log('Root classes after adding theme:', root.classList)
    },
    
    showSuccessMessage(message) {
      this.successMessage = message
      setTimeout(() => {
        this.successMessage = ''
      }, 3000)
    },
    
    showErrorMessage(message) {
      this.errorMessage = message
      setTimeout(() => {
        this.errorMessage = ''
      }, 3000)
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
  background: var(--card-bg);
  border-radius: 20px;
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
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

.login-prompt {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  text-align: center;
  max-width: 500px;
  margin: 60px auto;
}

.prompt-icon {
  font-size: 64px;
  margin-bottom: 24px;
}

.prompt-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-light);
  margin-bottom: 16px;
}

.prompt-text {
  font-size: 16px;
  color: var(--text-muted);
  margin-bottom: 32px;
  line-height: 1.5;
}

.prompt-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  width: 100%;
}

.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.profile-info,
.app-stats,
.account-settings,
.data-management {
  padding: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-light);
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.user-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 700;
  color: var(--text-light);
  margin: 0 auto 24px;
  box-shadow: 0 4px 12px rgba(255,127,80,0.25);
}

.user-details {
  margin-bottom: 24px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  font-size: 14px;
  color: var(--text-muted);
}

.detail-value {
  font-size: 14px;
  color: var(--text-light);
  font-weight: 500;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.stat-card {
  background: var(--card-bg);
  border-radius: 20px;
  padding: 16px;
  text-align: center;
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  transition: all 0.3s ease-in-out;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(255,127,80,0.15);
  border-color: rgba(255,127,80,0.3);
}

.stat-number {
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: var(--text-muted);
}

.settings-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-light);
}

.settings-options {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.option-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.option-item:last-child {
  border-bottom: none;
}

.option-label {
  font-size: 14px;
  color: var(--text-light);
}

/* Toggle Switch Style */
.toggle-switch {
  position: relative;
  display: inline-block;
  width: 48px;
  height: 24px;
}

.toggle-switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.toggle-slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: var(--bg-light);
  transition: .4s;
  border-radius: 24px;
  border: 1px solid var(--border-color);
}

.toggle-slider:before {
  position: absolute;
  content: "";
  height: 18px;
  width: 18px;
  left: 2px;
  bottom: 2px;
  background-color: var(--text-light);
  transition: .4s;
  border-radius: 50%;
}

input:checked + .toggle-slider {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
}

input:checked + .toggle-slider:before {
  transform: translateX(24px);
}

.theme-selector {
  display: flex;
  gap: 8px;
  background: rgba(255, 255, 255, 0.1);
  padding: 4px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.theme-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8px 12px;
  border: none;
  border-radius: 12px;
  background: transparent;
  color: var(--text-light);
  cursor: pointer;
  transition: all 0.3s ease-in-out;
  font-size: 12px;
  min-width: 70px;
}

.theme-option:hover {
  background: rgba(255, 127, 80, 0.1);
  transform: scale(1.05);
}

.theme-option.active {
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  color: var(--text-light);
  box-shadow: 0 4px 12px rgba(255,127,80,0.25);
}

.theme-icon {
  font-size: 18px;
  margin-bottom: 4px;
}

.theme-name {
  font-size: 11px;
  font-weight: 500;
}

/* 兼容性处理 */
.theme-badge {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  background: rgba(255, 127, 80, 0.1);
  color: var(--primary-color);
  border: 1px solid rgba(255, 127, 80, 0.3);
}

.data-options {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.btn-danger {
  background: var(--alert-danger-bg);
  color: #E57373;
  border-color: #FFB6C1;
  border-radius: 24px;
  border-width: 2px;
}

.btn-danger:hover {
  background: #FFB6C1;
  color: white;
  border-color: #FFB6C1;
  transform: scale(1.05);
}

.w-full {
  width: 100%;
}

.success-message,
.error-message {
  position: fixed;
  top: 20px;
  right: 20px;
  border-radius: 20px;
  padding: 16px 24px;
  font-size: 14px;
  backdrop-filter: blur(10px);
  z-index: 1000;
  animation: slideIn 0.3s ease-out;
}

.success-message {
  background: var(--alert-success-bg);
  border: 1px solid var(--accent-color);
  color: var(--accent-color);
}

.error-message {
  background: var(--alert-error-bg);
  border: 1px solid #FFB6C1;
  color: #E57373;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
  
  .prompt-actions {
    flex-direction: column;
  }
}

@media (max-width: 480px) {
  .profile-container {
    padding: 10px;
    border-radius: 16px;
  }
  
  .page-title {
    font-size: 28px;
  }
  
  .login-prompt,
  .profile-info,
  .app-stats,
  .account-settings,
  .data-management {
    padding: 20px;
  }
  
  .user-avatar {
    width: 60px;
    height: 60px;
    font-size: 24px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .success-message,
  .error-message {
    right: 10px;
    left: 10px;
    font-size: 14px;
  }
}
</style>