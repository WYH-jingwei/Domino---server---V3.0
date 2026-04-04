<template>
  <div class="login-container">
    <div class="login-box tech-card">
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
.login-container {
  min-height: calc(100vh - 150px);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px 20px;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(0, 180, 255, 0.05) 0%, transparent 70%);
  border-radius: 50%;
  z-index: -1;
}

.login-box {
  width: 100%;
  max-width: 400px;
  background: var(--card-bg);
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.4);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.login-box:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 56px rgba(0, 180, 255, 0.25);
  border-color: var(--primary-color);
}

.login-box::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 30px;
  color: var(--text-light);
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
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

/* 新增错误提示样式 */
.error-tip {
  color: var(--danger-color);
  font-size: 14px;
  text-align: center;
  padding: 8px;
  background: var(--alert-error-bg);
  border-radius: 8px;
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
  color: var(--secondary-color);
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

/* 响应式设计 */
@media (max-width: 480px) {
  .login-box {
    padding: 30px 20px;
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