<template>
  <div class="login-container">
    <div class="cute-bg-decorations">
      <span class="bg-decoration" style="top: 10%; left: 5%;">🌟</span>
      <span class="bg-decoration" style="top: 20%; right: 10%;">⭐</span>
      <span class="bg-decoration" style="bottom: 15%; left: 15%;">✨</span>
      <span class="bg-decoration" style="bottom: 25%; right: 20%;">🌈</span>
    </div>
    <div class="login-box tech-card">
      <div class="login-header-decorations">
        <span class="login-icon">🎓</span>
        <span class="login-icon">📚</span>
        <span class="login-icon">✏️</span>
      </div>
      <h2 class="login-title">用户登录</h2>
      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label for="username" class="form-label">用户名</label>
          <input
              type="text"
              id="username"
              v-model="username"
              class="tech-input"
              placeholder="请输入用户名"
              required
              autocomplete="username"
          />
        </div>
        <div class="form-group">
          <label for="password" class="form-label">密码</label>
          <input
              type="password"
              id="password"
              v-model="password"
              class="tech-input"
              placeholder="请输入密码"
              required
              autocomplete="current-password"
          />
        </div>
        <!-- 新增错误提示 -->
        <div v-if="error" class="error-tip">{{ error }}</div>
        <div class="form-options">
          <router-link to="/register" class="register-link">没有账号？立即注册</router-link>
        </div>
        <button
            type="submit"
            class="floating-btn btn-primary w-full"
            :disabled="loading"
        >
          <span v-if="!loading">登录</span>
          <span v-else class="loading"></span>
        </button>
      </form>
    </div>
    <div class="login-footer">
      <p class="login-footer-text">科技改变学习方式 | Domino英语音标查询</p>
    </div>
  </div>
</template>

<script>
// 引入封装的请求工具
import request from '../utils/request';

export default {
  name: 'LoginView',
  data() {
    return {
      username: '',
      password: '',
      loading: false,
      error: ''
    }
  },
  // 新增：进入登录页时清除无效token，确保路由守卫不误判
  mounted() {
    // 进入登录页时清除所有可能的旧用户信息，确保使用最新的登录信息
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('userInfo');
  },
  methods: {
    async handleLogin() {
      this.loading = true
      this.error = ''

      try {
        // 1. 发送登录请求（这部分保留你原来的代码）
        const response = await request.post('/auth/login', {
          username: this.username,
          password: this.password
        })

        // ========== 以下是需要修改的核心部分 ==========
        // 2. 保存token（保留） + 新增保存完整的userInfo对象（关键！）
        localStorage.setItem('token', response.token)
        // 替换原来的 localStorage.setItem('username', response.username)
        localStorage.setItem('userInfo', JSON.stringify({
          id: response.id, // 用户ID
          username: response.username, // 用户名
          email: response.email || '', // 邮箱（后端没返回就给空）
          role: response.role || '普通用户' // 角色（默认普通用户）
        }))

        // 3. 跳转地址从 '/' 改成 '/profile'（个人中心页）
        const redirect = this.$route.query.redirect || '/profile';
        this.$router.push(redirect).then(() => {
          // 保留刷新，确保个人中心能读取到最新的localStorage
          window.location.reload();
        })
        // ========== 修改结束 ==========

      } catch (err) {
        // 错误提示保留你原来的逻辑
        this.error = err.response?.data?.error || '登录失败，请检查用户名和密码'
        console.error('登录错误:', err)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.cute-bg-decorations {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

.bg-decoration {
  position: absolute;
  font-size: 30px;
  opacity: 0.6;
  animation: float 3s ease-in-out infinite;
}

.bg-decoration:nth-child(2) { animation-delay: 0.5s; }
.bg-decoration:nth-child(3) { animation-delay: 1s; }
.bg-decoration:nth-child(4) { animation-delay: 1.5s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(5deg); }
}

.login-header-decorations {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 15px;
}

.login-icon {
  font-size: 24px;
  animation: bounce 2s ease-in-out infinite;
}

.login-icon:nth-child(2) { animation-delay: 0.3s; }
.login-icon:nth-child(3) { animation-delay: 0.6s; }

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 150px);
  padding: 20px;
  position: relative;
  background: linear-gradient(180deg, rgba(255,245,247,0.4) 0%, rgba(255,250,240,0.4) 100%);
  border-radius: 24px;
  margin: 20px 0;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    url("data:image/svg+xml,%3Csvg width='70' height='70' viewBox='0 0 70 70' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cpath d='M35 0 L70 35 L35 70 L0 35 Z' fill='%23DDA0DD' fill-opacity='0.06'/%3E%3Ccircle cx='17.5' cy='17.5' r='10' fill='%23FFB6C1' fill-opacity='0.08'/%3E%3Ccircle cx='52.5' cy='52.5' r='10' fill='%2387CEEB' fill-opacity='0.08'/%3E%3C/svg%3E");
  pointer-events: none;
  z-index: 0;
}

.login-container::after {
  content: '💝 🔑 🎉';
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 26px;
  opacity: 0.15;
  letter-spacing: 12px;
  pointer-events: none;
  z-index: 0;
}

.login-box {
  width: 100%;
  max-width: 400px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.08);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease-in-out;
  z-index: 1;
}

.login-box::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(255,182,193,0.08) 0%, transparent 70%);
  border-radius: 50%;
  pointer-events: none;
}

.login-box:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(255,127,80,0.15);
  border-color: rgba(255,127,80,0.3);
}

.login-box::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #FF7F50, #FFB65F);
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 30px;
  color: var(--text-light);
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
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

.error-tip {
  color: #E57373;
  font-size: 14px;
  text-align: center;
  padding: 8px;
  background: var(--alert-error-bg);
  border-radius: 12px;
}

.form-options {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.register-link {
  font-size: 14px;
  color: var(--primary-color);
  text-decoration: none;
  transition: color 0.3s ease;
}

.register-link:hover {
  color: var(--primary-dark);
  text-decoration: underline;
}

.w-full {
  width: 100%;
}

.login-footer {
  margin-top: 30px;
  text-align: center;
}

.login-footer-text {
  font-size: 12px;
  color: var(--text-muted);
}

@media (max-width: 480px) {
  .login-box {
    padding: 30px 20px;
    border-radius: 20px;
  }

  .login-title {
    font-size: 24px;
  }

  .login-container {
    padding: 20px;
    min-height: calc(100vh - 100px);
  }
}
</style>