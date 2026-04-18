<template>
  <div class="app-container">
    <div class="cute-corner-decorations">
      <span class="cute-corner-decoration corner-top-left">🌟</span>
      <span class="cute-corner-decoration corner-top-right">⭐</span>
      <span class="cute-corner-decoration corner-bottom-left">✨</span>
      <span class="cute-corner-decoration corner-bottom-right">🌈</span>
    </div>
    
    <header class="main-header">
      <div class="header-content">
        <div class="logo-container">
          <h1 class="logo">🌟 Domino</h1>
          <span class="subtitle">少儿英语音标学习</span>
        </div>
        <nav class="main-nav" v-if="isLoggedIn">
          <router-link to="/" class="nav-link">🏠 首页</router-link>
          <router-link to="/query" class="nav-link">🔍 音标查询</router-link>
          <router-link to="/picture-book" class="nav-link">📚 绘本处理</router-link>
          <router-link to="/history" class="nav-link">📋 查询历史</router-link>
          <router-link to="/favorites" class="nav-link">⭐ 我的收藏</router-link>
          <router-link to="/rewards" class="nav-link points-nav-link">🎁 {{ userPoints }} 积分</router-link>
          <router-link to="/challenge" class="nav-link challenge-nav-link">🎮 闯关</router-link>
          <router-link to="/profile" class="nav-link">👤 个人中心</router-link>
          <router-link to="/admin" class="nav-link" v-if="isAdmin">⚙️ 管理员</router-link>
        </nav>
        <div class="auth-buttons" v-else>
          <router-link to="/login" class="floating-btn btn-small btn-primary">登录</router-link>
          <router-link to="/register" class="floating-btn btn-small btn-secondary">注册</router-link>
        </div>
      </div>
    </header>

    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="slide-fade" mode="out-in">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </transition>
      </router-view>
    </main>

    <div class="floating-nav-container" v-if="isLoggedIn">
      <button class="floating-nav-btn" @click="toggleFloatingMenu" :class="{ active: floatingMenuOpen }">
        <span class="nav-icon">☰</span>
      </button>
      <div class="floating-menu" v-if="floatingMenuOpen">
        <router-link to="/" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">🏠</span> 首页
        </router-link>
        <router-link to="/query" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">🔍</span> 音标查询
        </router-link>
        <router-link to="/picture-book" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">📚</span> 绘本处理
        </router-link>
        <router-link to="/history" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">📋</span> 查询历史
        </router-link>
        <router-link to="/favorites" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">⭐</span> 我的收藏
        </router-link>
        <router-link to="/profile" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">👤</span> 个人中心
        </router-link>
        <router-link to="/rewards" class="floating-menu-item" @click="toggleFloatingMenu">
          <span class="menu-icon">🎁</span> 学习奖励
        </router-link>
        <router-link to="/admin" class="floating-menu-item" @click="toggleFloatingMenu" v-if="isAdmin">
          <span class="menu-icon">⚙️</span> 管理员
        </router-link>
        <button class="floating-menu-item logout" @click="logout">
          <span class="menu-icon">🚪</span> 退出登录
        </button>
      </div>
    </div>

    <footer class="main-footer">
      <p>© 2025 Domino少儿英语音标学习 | 快乐学习，健康成长 🌈</p>
    </footer>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      isLoggedIn: false,
      floatingMenuOpen: false,
      isAdmin: false,
      isDark: false,
      userPoints: 0
    }
  },
  mounted() {
    this.checkLoginStatus()
    this.debugLoginStatus()
    this.initTheme()
    this.loadUserPoints()
    this.$router.afterEach(() => {
      this.floatingMenuOpen = false
      this.checkLoginStatus()
      if (this.isLoggedIn) {
        this.loadUserPoints()
      }
    })
    window.addEventListener('storage', this.handleStorageChange)
    window.addEventListener('focus', this.checkLoginStatus)
    window.addEventListener('refresh-points', this.loadUserPoints)
  },
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange)
    window.removeEventListener('focus', this.checkLoginStatus)
    window.removeEventListener('refresh-points', this.loadUserPoints)
  },
  methods: {
    async loadUserPoints() {
      if (!this.isLoggedIn) {
        this.userPoints = 0
        return
      }
      try {
        const userInfoStr = localStorage.getItem('userInfo')
        const userInfo = JSON.parse(userInfoStr)
        if (userInfo && userInfo.id) {
          const { fetchRewardBalance } = await import('@/modules/reward/api.js')
          const res = await fetchRewardBalance(userInfo.id)
          this.userPoints = res.points || 0
        }
      } catch (e) {
        console.error('加载积分失败:', e)
        this.userPoints = 0
      }
    },
    checkLoginStatus() {
      const token = localStorage.getItem('token')
      const isValidToken = !!token &&
          token !== 'undefined' &&
          token !== 'null' &&
          token !== '' &&
          token.length > 10
      this.isLoggedIn = isValidToken
      if (isValidToken) {
        try {
          const userInfoStr = localStorage.getItem('userInfo')
          if (userInfoStr) {
            const userInfo = JSON.parse(userInfoStr)
            this.isAdmin = userInfo.role === 'ROLE_ADMIN'
          } else {
            this.isAdmin = false
          }
        } catch (e) {
          console.error('解析用户信息失败:', e)
          this.isAdmin = false
        }
      } else {
        this.isAdmin = false
      }
      localStorage.setItem('loginValidated', isValidToken.toString())
    },
    initTheme() {
      const root = document.documentElement
      root.classList.remove('theme-light', 'theme-dark')
      const savedSettings = localStorage.getItem('userSettings')
      if (savedSettings) {
        try {
          const settings = JSON.parse(savedSettings)
          if (settings.theme === 'system') {
            const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
            root.classList.add(prefersDark ? 'theme-dark' : 'theme-light')
          } else if (settings.theme) {
            root.classList.add(`theme-${settings.theme}`)
          } else {
            root.classList.add('theme-light')
          }
        } catch (e) {
          console.error('初始化主题失败:', e)
          root.classList.add('theme-light')
        }
      } else {
        root.classList.add('theme-light')
      }
      if (!root.classList.contains('theme-dark') && !root.classList.contains('theme-light')) {
        root.classList.add('theme-light')
      }
      this.isDark = root.classList.contains('theme-dark')
    },
    toggleTheme() {
      this.isDark = !this.isDark
      const theme = this.isDark ? 'dark' : 'light'
      const root = document.documentElement
      root.classList.remove('theme-light', 'theme-dark')
      root.classList.add(`theme-${theme}`)
      localStorage.setItem('userSettings', JSON.stringify({ theme }))
    },
    debugLoginStatus() {
      const token = localStorage.getItem('token')
      console.log('=== App.vue 登录状态调试 ===')
      console.log('token值:', token)
      console.log('isLoggedIn:', this.isLoggedIn)
      console.log('=== 调试结束 ===')
    },
    toggleFloatingMenu() {
      this.floatingMenuOpen = !this.floatingMenuOpen
    },
    logout() {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('loginValidated')
      this.isLoggedIn = false
      this.floatingMenuOpen = false
      this.$router.push('/login')
      setTimeout(() => {
        if (typeof ElMessage !== 'undefined') {
          ElMessage.success('已成功退出登录')
        }
      }, 100)
    },
    handleStorageChange(e) {
      console.log('localStorage变化:', e.key, '=', e.newValue)
      if (e.key === 'token') {
        this.checkLoginStatus()
      }
    }
  }
}
</script>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  position: relative;
}

.cute-corner-decorations {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 9999;
}

.main-header {
  background: var(--card-bg);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 48px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-container {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.logo {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
  margin: 0;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  font-size: 12px;
  color: var(--text-muted);
  font-weight: 400;
}

.main-nav {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.nav-link {
  color: var(--text-light);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s ease-in-out;
  position: relative;
  white-space: nowrap;
}

.nav-link:hover {
  color: var(--primary-color);
  background: var(--primary-light);
  transform: scale(1.05);
}

.nav-link.router-link-active {
  color: white;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  font-weight: 600;
}

.points-nav-link {
  background: linear-gradient(135deg, #FFE066, #FFD700);
  color: #8B4513 !important;
  font-weight: 700;
  animation: pointsPulse 2s ease-in-out infinite;
}

.points-nav-link:hover {
  transform: scale(1.08) translateY(-2px) !important;
  box-shadow: 0 4px 12px rgba(255,215,0,0.4);
}

@keyframes pointsPulse {
  0%, 100% { box-shadow: 0 2px 6px rgba(255,215,0,0.3); }
  50% { box-shadow: 0 4px 12px rgba(255,215,0,0.5); }
}

.challenge-nav-link {
  background: linear-gradient(135deg, #FF6B6B, #FF8E53);
  color: white !important;
  font-weight: 700;
  animation: challengePulse 2s ease-in-out infinite;
}

.challenge-nav-link:hover {
  transform: scale(1.08) translateY(-2px) !important;
  box-shadow: 0 4px 12px rgba(255,107,107,0.4);
}

@keyframes challengePulse {
  0%, 100% { box-shadow: 0 2px 6px rgba(255,107,107,0.3); }
  50% { box-shadow: 0 4px 12px rgba(255,107,107,0.5); }
}

.auth-buttons {
  display: flex;
  gap: 12px;
}

.btn-small {
  padding: 8px 16px;
  font-size: 14px;
  min-width: auto;
}

.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 32px 48px;
  position: relative;
  overflow: hidden;
}

.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.5s cubic-bezier(0.65, 0, 0.35, 1);
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
}

.slide-fade-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.slide-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.floating-nav-container {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1001;
}

.floating-nav-btn {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  border: none;
  color: white;
  font-size: 22px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(255,127,80,0.3);
  transition: all 0.3s ease-in-out;
  display: flex;
  align-items: center;
  justify-content: center;
}

.floating-nav-btn:hover,
.floating-nav-btn.active {
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(255,127,80,0.4);
}

.floating-menu {
  position: absolute;
  bottom: 66px;
  right: 0;
  background: var(--card-bg);
  border-radius: 20px;
  border: 1px solid var(--border-color);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
  padding: 8px 0;
  min-width: 180px;
  animation: slideUp 0.3s ease;
}

.floating-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  color: var(--text-light);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease-in-out;
  cursor: pointer;
  border: none;
  background: none;
  width: 100%;
  text-align: left;
}

.floating-menu-item:hover {
  background: var(--primary-light);
  color: var(--primary-color);
}

.floating-menu-item.logout:hover {
  background: var(--alert-error-bg);
  color: #E57373;
}

.menu-icon {
  font-size: 16px;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.main-footer {
  background: var(--footer-bg);
  border-top: 1px solid var(--border-color);
  padding: 20px;
  text-align: center;
  color: var(--text-muted);
  font-size: 14px;
}

@media (max-width: 1199px) {
  .header-content {
    padding: 16px 24px;
  }
  .main-content {
    padding: 24px;
  }
}

@media (max-width: 768px) {
  .main-nav {
    display: none;
  }

  .logo {
    font-size: 24px;
  }

  .main-content {
    padding: 20px 16px;
  }

  .floating-nav-container {
    bottom: 20px;
    right: 20px;
  }

  .floating-nav-btn {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
}
</style>
