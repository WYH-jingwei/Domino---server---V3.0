<template>
  <nav class="navbar">
    <div class="navbar-left">
      <h1>Domino</h1>
      <p>英语音标查询程序</p>
    </div>
    <div class="navbar-right">
      <!-- 已登录：显示功能导航 -->
      <div v-if="isLoggedIn">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/query" class="nav-link">音标查询</router-link>
        <router-link to="/picture-book" class="nav-link">绘本处理</router-link>
        <router-link to="/history" class="nav-link">查询历史</router-link>
        <router-link to="/favorites" class="nav-link">我的收藏</router-link>
        <router-link to="/srs" class="nav-link">今日复习</router-link>
        <router-link to="/pronunciation" class="nav-link">发音检验</router-link>
        <router-link to="/rewards" class="nav-link">积分</router-link>
        <router-link to="/comments" class="nav-link">评论</router-link>
        <router-link to="/profile" class="nav-link">个人中心</router-link>
      </div>
      <!-- 未登录：显示登录/注册 -->
      <div v-else>
        <router-link to="/login" class="nav-link">登录</router-link>
        <router-link to="/register" class="nav-link btn-register">注册</router-link>
      </div>
    </div>
  </nav>
</template>

<script>
export default {
  name: 'Navbar',
  computed: {
    // 使用与App.vue一致的登录状态验证
    isLoggedIn() {
      const validated = localStorage.getItem('loginValidated')

      // 如果loginValidated不存在，则进行本地验证
      if (validated === null) {
        return this.validateLocalToken()
      }

      return validated === 'true'
    }
  },
  mounted() {
    // 监听localStorage变化，同步导航栏状态
    window.addEventListener('storage', this.handleStorageChange)

    // 页面加载时进行一次验证（确保状态正确）
    this.forceValidation()
  },
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange)
  },
  methods: {
    // 本地token验证（与App.vue保持一致的逻辑）
    validateLocalToken() {
      const token = localStorage.getItem('token')

      // 严格验证token是否为有效字符串
      const isValidToken = !!token &&
          token !== 'undefined' &&
          token !== 'null' &&
          token !== '' &&
          token.length > 10  // 确保token有一定长度

      // 更新loginValidated标志
      localStorage.setItem('loginValidated', isValidToken.toString())

      return isValidToken
    },

    // 强制验证（用于初始化）
    forceValidation() {
      // 检查是否需要验证
      if (localStorage.getItem('loginValidated') === null) {
        this.validateLocalToken()
      }

      // 调试信息
      this.debugStatus()
    },

    handleStorageChange(e) {
      console.log('Navbar: localStorage变化', e.key)

      if (e.key === 'token') {
        // token变化时重新验证
        this.validateLocalToken()
        this.$forceUpdate() // 强制更新组件状态
      } else if (e.key === 'loginValidated') {
        // loginValidated变化时更新状态
        this.$forceUpdate()
      }
    },

    // 调试信息
    debugStatus() {
      const token = localStorage.getItem('token')
      const validated = localStorage.getItem('loginValidated')

      console.log('=== Navbar.vue 登录状态调试 ===')
      console.log('token存在:', !!token)
      console.log('token长度:', token ? token.length : 0)
      console.log('loginValidated:', validated)
      console.log('isLoggedIn计算结果:', this.isLoggedIn)
      console.log('=== Navbar调试结束 ===')
    }
  }
}
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px 24px;
  background: rgba(10, 25, 41, 0.95);
  border-bottom: 1px solid rgba(0, 180, 255, 0.3);
  gap: 12px 20px;
}

.navbar-left h1 {
  font-size: 24px;
  color: var(--text-light);
  margin: 0;
}

.navbar-left p {
  font-size: 12px;
  color: var(--text-muted);
  margin: 0;
}

.navbar-right {
  display: flex;
  gap: 8px 14px;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
  max-width: 75%;
}

.nav-link {
  color: var(--text-color);
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
  white-space: nowrap;
}

.nav-link:hover {
  color: var(--primary-color);
}

.btn-register {
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
  padding: 6px 12px;
  border-radius: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    padding: 12px 16px;
  }

  .navbar-left h1 {
    font-size: 20px;
  }

  .navbar-right {
    gap: 8px 10px;
    max-width: 100%;
    justify-content: center;
  }

  .nav-link {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .navbar {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }

  .navbar-right {
    flex-wrap: wrap;
    justify-content: center;
  }
}
</style>