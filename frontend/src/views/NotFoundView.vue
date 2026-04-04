<template>
  <div class="not-found-container">
    <div class="error-code">404</div>
    <h1 class="error-title">页面未找到</h1>
    <p class="error-message">您访问的页面不存在或已被移除。</p>
    <div class="error-image">🔍</div>
    <div class="error-actions">
      <router-link to="/" class="floating-btn btn-primary">
        返回首页
      </router-link>
      <button class="floating-btn btn-secondary" @click="goBack">
        返回上一页
      </button>
    </div>
    <div class="suggestions">
      <h3 class="suggestions-title">您可能想访问：</h3>
      <div class="suggestion-links">
        <router-link to="/search" class="suggestion-link">
          🔍 音标查询
        </router-link>
        <router-link to="/history" class="suggestion-link">
          📋 查询历史
        </router-link>
        <router-link to="/favorites" class="suggestion-link">
          ⭐ 我的收藏
        </router-link>
        <router-link to="/profile" class="suggestion-link">
          👤 个人中心
        </router-link>
      </div>
    </div>
    <div class="tech-details">
      <p class="detail-text">URL: {{ currentPath }}</p>
      <p class="detail-text">时间: {{ currentTime }}</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NotFoundView',
  data() {
    return {
      currentPath: '',
      currentTime: ''
    }
  },
  mounted() {
    this.updatePageInfo()
    this.setupAnimation()
  },
  methods: {
    updatePageInfo() {
      this.currentPath = window.location.pathname + window.location.search
      this.currentTime = new Date().toLocaleString('zh-CN')
    },
    
    setupAnimation() {
      // 添加错误代码的动画效果
      const errorCode = document.querySelector('.error-code')
      if (errorCode) {
        errorCode.style.animation = 'pulse 2s infinite'
      }
    },
    
    goBack() {
      if (window.history.length > 1) {
        window.history.back()
      } else {
        this.$router.push('/')
      }
    }
  }
}
</script>

<style scoped>
.not-found-container {
  min-height: calc(100vh - 150px);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  position: relative;
  background: linear-gradient(135deg, rgba(10, 25, 41, 0.9) 0%, rgba(16, 24, 39, 0.95) 100%);
}

.not-found-container::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(0, 180, 255, 0.05) 0%, transparent 70%);
  border-radius: 50%;
  z-index: -1;
}

.error-code {
  font-size: 120px;
  font-weight: 800;
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 20px;
  opacity: 0.9;
  position: relative;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.9;
  }
  50% {
    transform: scale(1.05);
    opacity: 1;
  }
}

.error-title {
  font-size: 36px;
  font-weight: 700;
  color: var(--text-light);
  margin-bottom: 16px;
}

.error-message {
  font-size: 18px;
  color: var(--text-muted);
  margin-bottom: 32px;
  max-width: 500px;
  line-height: 1.5;
}

.error-image {
  font-size: 80px;
  margin-bottom: 32px;
  opacity: 0.7;
}

.error-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 60px;
}

.suggestions {
  max-width: 500px;
  width: 100%;
  margin-bottom: 40px;
  background: rgba(16, 24, 39, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 24px;
  backdrop-filter: blur(10px);
}

.suggestions-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-light);
  margin-bottom: 20px;
}

.suggestion-links {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}

.suggestion-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  background: rgba(16, 24, 39, 0.5);
  color: var(--text-light);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.suggestion-link:hover {
  background: rgba(0, 180, 255, 0.1);
  border-color: var(--primary-color);
  transform: translateY(-2px);
}

.tech-details {
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  gap: 32px;
  font-size: 12px;
  color: var(--text-muted);
  opacity: 0.8;
}

.detail-text {
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .error-code {
    font-size: 100px;
  }
  
  .error-title {
    font-size: 28px;
  }
  
  .error-actions {
    flex-direction: column;
    width: 100%;
    max-width: 300px;
  }
  
  .suggestion-links {
    grid-template-columns: 1fr 1fr;
  }
  
  .tech-details {
    flex-direction: column;
    gap: 8px;
    bottom: 10px;
  }
}

@media (max-width: 480px) {
  .not-found-container {
    padding: 20px 10px;
    min-height: calc(100vh - 100px);
  }
  
  .error-code {
    font-size: 80px;
  }
  
  .error-title {
    font-size: 24px;
  }
  
  .error-message {
    font-size: 16px;
  }
  
  .error-image {
    font-size: 60px;
  }
  
  .suggestions {
    padding: 16px;
  }
  
  .suggestion-links {
    grid-template-columns: 1fr;
  }
  
  .tech-details {
    display: none;
  }
}
</style>