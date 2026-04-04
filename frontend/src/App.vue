<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <header class="main-header">
      <div class="header-content">
        <div class="logo-container">
          <h1 class="logo">Domino</h1>
          <span class="subtitle">英语音标查询程序</span>
        </div>
        <nav class="main-nav" v-if="isLoggedIn">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/query" class="nav-link">音标查询</router-link>
          <router-link to="/picture-book" class="nav-link">绘本处理</router-link>
          <router-link to="/history" class="nav-link">查询历史</router-link>
          <router-link to="/favorites" class="nav-link">我的收藏</router-link>
          <router-link to="/profile" class="nav-link">个人中心</router-link>
          <router-link to="/admin" class="nav-link" v-if="isAdmin">管理员控制台</router-link>
        </nav>
        <div class="auth-buttons" v-else>
          <router-link to="/login" class="floating-btn btn-small">登录</router-link>
          <router-link to="/register" class="floating-btn btn-small btn-secondary">注册</router-link>
        </div>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="slide-fade" mode="out-in">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </transition>
      </router-view>
    </main>

    <!-- 悬浮导航按钮（移动端） -->
    <div class="floating-nav-container" v-if="isLoggedIn">
      <button class="floating-nav-btn" @click="toggleFloatingMenu" :class="{ active: floatingMenuOpen }">
        <span class="nav-icon">≡</span>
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
        <router-link to="/admin" class="floating-menu-item" @click="toggleFloatingMenu" v-if="isAdmin">
          <span class="menu-icon">⚙️</span> 管理员控制台
        </router-link>
        <button class="floating-menu-item logout" @click="logout">
          <span class="menu-icon">🚪</span> 退出登录
        </button>
      </div>
    </div>

    <!-- 页脚 -->
    <footer class="main-footer">
      <p>© 2025 Domino英语音标批量查询程序 | 科技改变学习</p>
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
      isDark: false
    }
  },
  mounted() {
    // 初始检查登录状态（带调试信息）
    this.checkLoginStatus()

    // 调试信息
    this.debugLoginStatus()

    // 初始化主题
    this.initTheme()

    // 监听路由变化：1. 关闭悬浮菜单 2. 实时更新登录状态
    this.$router.afterEach(() => {
      this.floatingMenuOpen = false
      this.checkLoginStatus() // 关键：路由跳转后重新检查登录状态
    })

    // 监听localStorage变化（跨标签页登录同步）
    window.addEventListener('storage', this.handleStorageChange)

    // 添加页面聚焦时检查状态（用户可能在另一个标签页登录/注销）
    window.addEventListener('focus', this.checkLoginStatus)
  },
  beforeUnmount() {
    // 移除监听，避免内存泄漏
    window.removeEventListener('storage', this.handleStorageChange)
    window.removeEventListener('focus', this.checkLoginStatus)
  },
  methods: {
    // 严格检查登录状态（核心方法）
    checkLoginStatus() {
      const token = localStorage.getItem('token')

      // 严格验证token是否为有效字符串
      const isValidToken = !!token &&
          token !== 'undefined' &&
          token !== 'null' &&
          token !== '' &&
          token.length > 10  // 确保token有一定长度（JWT通常较长）

      this.isLoggedIn = isValidToken

      // 检查是否为管理员角色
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

      // 同步状态到localStorage，让Navbar.vue也能读取
      localStorage.setItem('loginValidated', isValidToken.toString())
    },

    // 初始化主题
    initTheme() {
      const root = document.documentElement
      root.classList.remove('theme-light', 'theme-dark')
      
      const savedSettings = localStorage.getItem('userSettings')
      if (savedSettings) {
        try {
          const settings = JSON.parse(savedSettings)
          
          // 根据保存的主题偏好应用对应类名
          if (settings.theme === 'system') {
            const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
            root.classList.add(prefersDark ? 'theme-dark' : 'theme-light')
          } else if (settings.theme) {
            root.classList.add(`theme-${settings.theme}`)
          } else {
            // 默认使用深色主题
            root.classList.add('theme-dark')
          }
        } catch (e) {
          console.error('初始化主题失败:', e)
          // 初始化失败时默认使用深色主题
          root.classList.add('theme-dark')
        }
      } else {
        // 没有保存设置时，默认使用深色主题
        root.classList.add('theme-dark')
      }
      
      // 确保始终有一个主题类
      if (!root.classList.contains('theme-dark') && !root.classList.contains('theme-light')) {
        root.classList.add('theme-dark')
      }

      this.isDark = root.classList.contains('theme-dark')
      
      // 调试信息
      console.log('主题类:', root.classList)
      console.log('文字颜色变量:', getComputedStyle(root).getPropertyValue('--text-light'))
    },

    toggleTheme() {
      this.isDark = !this.isDark
      const theme = this.isDark ? 'dark' : 'light'
      const root = document.documentElement
      root.classList.remove('theme-light', 'theme-dark')
      root.classList.add(`theme-${theme}`)
      localStorage.setItem('userSettings', JSON.stringify({ theme }))
    },

    // 调试信息
    debugLoginStatus() {
      const token = localStorage.getItem('token')
      console.log('=== App.vue 登录状态调试 ===')
      console.log('token值:', token)
      console.log('token类型:', typeof token)
      console.log('token长度:', token ? token.length : 0)
      console.log('isLoggedIn:', this.isLoggedIn)
      console.log('loginValidated:', localStorage.getItem('loginValidated'))
      console.log('当前时间:', new Date().toLocaleString())
      console.log('=== 调试结束 ===')
    },

    toggleFloatingMenu() {
      this.floatingMenuOpen = !this.floatingMenuOpen
    },

    logout() {
      // 清除所有登录相关数据
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('loginValidated')

      this.isLoggedIn = false
      this.floatingMenuOpen = false

      // 跳转到登录页
      this.$router.push('/login')

      // 显示退出成功提示
      setTimeout(() => {
        if (typeof ElMessage !== 'undefined') {
          ElMessage.success('已成功退出登录')
        }
      }, 100)
    },

    // 监听localStorage变化（比如登录后token更新）
    handleStorageChange(e) {
      console.log('localStorage变化:', e.key, '=', e.newValue)
      if (e.key === 'token') {
        this.checkLoginStatus() // 同步更新登录状态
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
}

/* 顶部导航 */
.main-header {
  background: var(--card-bg);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-container {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.logo {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
  margin: 0;
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  font-size: 12px;
  color: var(--text-muted);
}

.main-nav {
  display: flex;
  gap: 24px;
}

.nav-link {
  color: var(--text-light);
  text-decoration: none;
  font-size: 16px;
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 6px;
  transition: all 0.3s ease;
  position: relative;
}

.nav-link:hover {
  color: var(--primary-color);
  background: var(--alert-success-bg);
}

.nav-link.router-link-active {
  color: var(--primary-color);
  font-weight: 600;
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: var(--primary-color);
  border-radius: 1px;
}

.auth-buttons {
  display: flex;
  gap: 12px;
}

.btn-small {
  padding: 8px 16px;
  font-size: 14px;
}

.btn-secondary {
  background: linear-gradient(45deg, var(--secondary-color), var(--primary-color));
}

/* 主要内容 */
.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 40px 20px;
}

/* 页面过渡动画 - 丝滑渐进式 */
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
  transform: translateX(20px) scale(0.98);
  filter: blur(4px);
}

.slide-fade-leave-to {
  opacity: 0;
  transform: translateX(-20px) scale(0.98);
  filter: blur(4px);
}

/* 确保主内容区域有相对定位，使绝对定位的过渡元素正常工作 */
.main-content {
  position: relative;
  overflow: hidden;
}

/* 悬浮导航按钮 */
.floating-nav-container {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1001;
}

.floating-nav-btn {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(45deg, var(--primary-color), var(--primary-dark));
  border: none;
  color: var(--text-light);
  font-size: 24px;
  cursor: pointer;
  box-shadow: var(--border-glow);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.floating-nav-btn:hover,
.floating-nav-btn.active {
  transform: rotate(90deg) scale(1.1);
  box-shadow: 0 0 15px var(--primary-color), 0 0 40px rgba(0, 180, 255, 0.6);
}

.floating-menu {
  position: absolute;
  bottom: 70px;
  right: 0;
  background: var(--card-bg);
  backdrop-filter: blur(15px);
  border-radius: 12px;
  border: 1px solid var(--border-color);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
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
  transition: all 0.3s ease;
  cursor: pointer;
}

.floating-menu-item:hover {
  background: var(--primary-light);
  color: var(--primary-color);
}

.floating-menu-item.logout:hover {
  background: var(--alert-error-bg);
  color: var(--danger-color);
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

/* 页脚 */
.main-footer {
  background: var(--footer-bg);
  backdrop-filter: blur(10px);
  border-top: 1px solid var(--border-color);
  padding: 20px;
  text-align: center;
  color: var(--text-muted);
  font-size: 14px;
}

/* 响应式设计 */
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