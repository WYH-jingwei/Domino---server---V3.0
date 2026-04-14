<template>
  <nav class="navbar">
    <div class="navbar-left">
      <h1>🌟 Domino</h1>
      <p>少儿英语音标学习</p>
    </div>
    <div class="navbar-right">
      <div v-if="isLoggedIn">
        <router-link to="/" class="nav-link">🏠 首页</router-link>
        <router-link to="/query" class="nav-link">🔍 音标查询</router-link>
        <router-link to="/picture-book" class="nav-link">📚 绘本处理</router-link>
        <router-link to="/history" class="nav-link">📋 查询历史</router-link>
        <router-link to="/favorites" class="nav-link">⭐ 我的收藏</router-link>
        <router-link to="/srs" class="nav-link">🧠 今日复习</router-link>
        <router-link to="/pronunciation" class="nav-link">🎤 发音检验</router-link>
        <router-link to="/rewards" class="nav-link">🏅 积分</router-link>
        <router-link to="/comments" class="nav-link">💬 评论</router-link>
        <router-link to="/profile" class="nav-link">👤 个人中心</router-link>
      </div>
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
    isLoggedIn() {
      const validated = localStorage.getItem('loginValidated')
      if (validated === null) {
        return this.validateLocalToken()
      }
      return validated === 'true'
    }
  },
  mounted() {
    window.addEventListener('storage', this.handleStorageChange)
    this.forceValidation()
  },
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange)
  },
  methods: {
    validateLocalToken() {
      const token = localStorage.getItem('token')
      const isValidToken = !!token &&
          token !== 'undefined' &&
          token !== 'null' &&
          token !== '' &&
          token.length > 10
      localStorage.setItem('loginValidated', isValidToken.toString())
      return isValidToken
    },
    forceValidation() {
      if (localStorage.getItem('loginValidated') === null) {
        this.validateLocalToken()
      }
    },
    handleStorageChange(e) {
      if (e.key === 'token') {
        this.validateLocalToken()
        this.$forceUpdate()
      } else if (e.key === 'loginValidated') {
        this.$forceUpdate()
      }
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
  background: var(--card-bg);
  border-bottom: 1px solid var(--border-color);
  gap: 12px 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.navbar-left h1 {
  font-size: 24px;
  color: var(--primary-color);
  margin: 0;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.navbar-left p {
  font-size: 12px;
  color: var(--text-muted);
  margin: 0;
}

.navbar-right {
  display: flex;
  gap: 6px;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
  max-width: 75%;
}

.nav-link {
  color: var(--text-light);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease-in-out;
  white-space: nowrap;
  padding: 6px 12px;
  border-radius: 20px;
  font-weight: 500;
}

.nav-link:hover {
  color: var(--primary-color);
  background: var(--primary-light);
  transform: scale(1.05);
}

.nav-link.router-link-active {
  color: white;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
}

.btn-register {
  color: var(--primary-color);
  border: 2px solid var(--primary-color);
  padding: 6px 16px;
  border-radius: 20px;
}

.btn-register:hover {
  background: var(--primary-light);
}

@media (max-width: 768px) {
  .navbar {
    padding: 12px 16px;
  }

  .navbar-left h1 {
    font-size: 20px;
  }

  .navbar-right {
    gap: 4px;
    max-width: 100%;
    justify-content: center;
  }

  .nav-link {
    font-size: 13px;
    padding: 4px 8px;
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
