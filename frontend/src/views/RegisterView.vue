<template>
  <div class="register-container">
    <div class="register-box tech-card">
      <h2 class="register-title">用户注册</h2>
      <form @submit.prevent="handleRegister" class="register-form">
        <div class="form-group">
          <label for="username" class="form-label">用户名</label>
          <input
            type="text"
            id="username"
            v-model="username"
            class="tech-input"
            placeholder="请输入用户名"
            required
            minlength="3"
            maxlength="20"
          />
        </div>
        <div class="form-group">
          <label for="email" class="form-label">邮箱</label>
          <input
            type="email"
            id="email"
            v-model="email"
            class="tech-input"
            placeholder="请输入邮箱"
            required
          />
        </div>
        <div class="form-group">
          <label for="password" class="form-label">密码</label>
          <input
            type="password"
            id="password"
            v-model="password"
            class="tech-input"
            placeholder="请输入密码（至少6位）"
            required
            minlength="6"
          />
        </div>
        <div class="form-group">
          <label for="confirmPassword" class="form-label">确认密码</label>
          <input
            type="password"
            id="confirmPassword"
            v-model="confirmPassword"
            class="tech-input"
            placeholder="请再次输入密码"
            required
          />
        </div>
        <div v-if="error" class="error-tip">{{ error }}</div>
        <div class="form-options">
          <router-link to="/login" class="login-link">已有账号？立即登录</router-link>
        </div>
        <button
          type="submit"
          class="floating-btn btn-primary w-full"
          :disabled="loading || !isFormValid"
        >
          <span v-if="!loading">注册</span>
          <span v-else class="loading"></span>
        </button>
      </form>
    </div>
    <div class="register-footer">
      <p class="register-footer-text">注册即表示您同意我们的服务条款和隐私政策</p>
    </div>
  </div>
</template>

<script>
import request from '../utils/request'

export default {
  name: 'RegisterView',
  data() {
    return {
      username: '',
      email: '',
      password: '',
      confirmPassword: '',
      loading: false,
      error: ''
    }
  },
  computed: {
    isFormValid() {
      return (
        this.username.length >= 3 &&
        this.email.includes('@') &&
        this.password.length >= 6 &&
        this.password === this.confirmPassword
      )
    }
  },
  methods: {
    async handleRegister() {
      if (!this.isFormValid) {
        this.error = '请检查表单信息是否完整正确'
        return
      }
      
      this.loading = true
      this.error = ''
      
      try {
        // 使用自定义的request模块发送注册请求
        const response = await request.post('/auth/register', {
          username: this.username,
          email: this.email,
          password: this.password
        })
        
        // 请求成功
        // 注意：注册接口返回的是{message: '注册成功'}，没有token和userInfo
        this.$router.push('/login')  // 跳转到登录页
        
        // 模拟响应数据
        // const mockResponse = {
        //   data: {
        //     message: '注册成功',
        //     token: 'mock-jwt-token-' + Date.now(),
        //     userInfo: {
        //       username: this.username,
        //       email: this.email,
        //       role: 'USER'
        //     }
        //   }
        // }
        
        // 模拟网络延迟
        // await new Promise(resolve => setTimeout(resolve, 1500))
        
        // // 保存token和用户信息到localStorage
        // localStorage.setItem('token', mockResponse.data.token)
        // localStorage.setItem('userInfo', JSON.stringify(mockResponse.data.userInfo))
        //
        // // 跳转到首页
        // this.$router.push('/')
      } catch (err) {
        this.error = err.response?.data?.error || err.response?.data?.message || '注册失败，请稍后重试'
        console.error('注册错误:', err)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.register-container {
  min-height: calc(100vh - 150px);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px 20px;
  position: relative;
}

.register-container::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(0, 229, 255, 0.05) 0%, transparent 70%);
  border-radius: 50%;
  z-index: -1;
}

.register-box {
    width: 100%;
    max-width: 450px;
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

  .register-box:hover {
    transform: translateY(-5px);
    box-shadow: 0 20px 56px rgba(0, 180, 255, 0.25);
    border-color: var(--primary-color);
  }

.register-box::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, var(--secondary-color), var(--primary-color));
}

.register-title {
  font-size: 28px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 30px;
  color: var(--text-light);
  background: linear-gradient(45deg, var(--secondary-color), var(--primary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.register-form {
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
  color: #ff4d4f;
  font-size: 14px;
  text-align: center;
  margin-top: -10px;
}

.form-options {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.login-link {
  font-size: 14px;
  color: var(--secondary-color);
  text-decoration: none;
  transition: color 0.3s ease;
}

.login-link:hover {
  color: var(--primary-color);
  text-decoration: underline;
}

.w-full {
  width: 100%;
}

.register-footer {
  margin-top: 30px;
  text-align: center;
}

.register-footer-text {
  font-size: 12px;
  color: var(--text-muted);
  max-width: 400px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .register-box {
    padding: 30px 20px;
  }
  
  .register-title {
    font-size: 24px;
  }
  
  .register-container {
    padding: 20px;
    min-height: calc(100vh - 100px);
  }
}
</style>
