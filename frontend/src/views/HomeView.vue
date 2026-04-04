<template>
  <div class="home-container">
    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">
          <span class="highlight">Domino</span> 英语音标查询
        </h1>
        <p class="hero-subtitle">
          批量导入、高效查询、一键导出，让学习更高效
        </p>
        <div class="hero-actions">
          <!-- 已登录：显示开始查询 -->
          <router-link to="/query" class="floating-btn btn-primary" v-if="isLoggedIn">
            开始查询
          </router-link>

          <!-- 未登录：显示登录和注册按钮 -->
          <div v-else class="login-actions">
            <router-link to="/login" class="floating-btn btn-primary">
              登录开始
            </router-link>
            <router-link to="/register" class="floating-btn btn-outline">
              免费注册
            </router-link>
          </div>
        </div>
      </div>
      <div class="hero-visual">
        <div class="visual-element">
          <div class="glowing-circle"></div>
          <div class="tech-lines"></div>
        </div>
      </div>
    </section>

    <!-- 功能特点 -->
    <section class="features-section">
      <h2 class="section-title">核心功能</h2>
      <div class="features-grid">
        <div class="feature-card tech-card">
          <div class="feature-icon">📁</div>
          <h3 class="feature-title">批量导入</h3>
          <p class="feature-description">
            支持TXT/CSV文件批量导入，一次处理多个单词，效率提升数倍
          </p>
        </div>
        <div class="feature-card tech-card">
          <div class="feature-icon">🔍</div>
          <h3 class="feature-title">精准查询</h3>
          <p class="feature-description">
            区分英式音标和美式音标，提供准确发音参考
          </p>
        </div>
        <div class="feature-card tech-card">
          <div class="feature-icon">📊</div>
          <h3 class="feature-title">历史记录</h3>
          <p class="feature-description">
            自动保存查询历史，方便重复查看和学习
          </p>
        </div>
        <div class="feature-card tech-card">
          <div class="feature-icon">📤</div>
          <h3 class="feature-title">多种导出</h3>
          <p class="feature-description">
            支持Excel/PDF格式导出，方便分享和打印
          </p>
        </div>
        <div class="feature-card tech-card">
          <div class="feature-icon">⭐</div>
          <h3 class="feature-title">单词收藏</h3>
          <p class="feature-description">
            个性化单词收藏功能，支持分类管理重点词汇
          </p>
        </div>
        <div class="feature-card tech-card">
          <div class="feature-icon">⚡</div>
          <h3 class="feature-title">极速体验</h3>
          <p class="feature-description">
            智能缓存技术，查询速度提升，流畅无等待
          </p>
        </div>
      </div>
    </section>

    <!-- 登录后：学习功能快捷入口（避免导航项过多不易发现） -->
    <section class="quick-entry-section" v-if="isLoggedIn">
      <h2 class="section-title">学习功能快捷入口</h2>
      <div class="quick-entry-grid">
        <router-link to="/srs" class="quick-entry-card tech-card">
          <div class="feature-icon">🧠</div>
          <h3 class="feature-title">今日复习（SRS）</h3>
          <p class="feature-description">艾宾浩斯复习卡片与复习计划</p>
        </router-link>
        <router-link to="/rewards" class="quick-entry-card tech-card">
          <div class="feature-icon">🏅</div>
          <h3 class="feature-title">学习奖励积分</h3>
          <p class="feature-description">查看积分余额与最近奖励流水</p>
        </router-link>
        <router-link to="/comments" class="quick-entry-card tech-card">
          <div class="feature-icon">💬</div>
          <h3 class="feature-title">评论区</h3>
          <p class="feature-description">按对象查看、发布和删除评论</p>
        </router-link>
      </div>
    </section>

    <!-- 使用流程 -->
    <section class="process-section">
      <h2 class="section-title">简单三步，轻松使用</h2>
      <div class="process-steps">
        <div class="step">
          <div class="step-number">1</div>
          <h3 class="step-title">上传文件或输入单词</h3>
          <p class="step-description">
            选择包含单词的TXT/CSV文件，或直接输入单词列表
          </p>
        </div>
        <div class="step-divider">→</div>
        <div class="step">
          <div class="step-number">2</div>
          <h3 class="step-title">点击查询按钮</h3>
          <p class="step-description">
            系统将自动批量查询每个单词的音标信息
          </p>
        </div>
        <div class="step-divider">→</div>
        <div class="step">
          <div class="step-number">3</div>
          <h3 class="step-title">查看或导出结果</h3>
          <p class="step-description">
            实时查看查询结果，支持Excel/PDF格式导出
          </p>
        </div>
      </div>
    </section>

    <!-- 悬浮CTA按钮 -->
    <div class="floating-cta" v-if="!isLoggedIn">
      <div class="cta-content">
        <h3 class="cta-title">立即开始你的英语学习之旅！</h3>
        <p class="cta-description">注册账号，享受完整功能体验</p>
        <router-link to="/register" class="floating-btn btn-primary">
          免费注册
        </router-link>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HomeView',
  data() {
    return {
      isLoggedIn: false
    }
  },
  mounted() {
    this.checkLoginStatus()
    // 添加监听，实时响应登录状态变化
    window.addEventListener('storage', this.handleStorageChange)
  },
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange)
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token')
      // 确保有效token（不是空字符串或无效值）
      this.isLoggedIn = !!token && token !== 'null' && token !== 'undefined'
    },
    handleStorageChange(e) {
      if (e.key === 'token') {
        this.checkLoginStatus()
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  position: relative;
}

.quick-entry-section {
  margin: 26px 0 10px;
}

.quick-entry-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.quick-entry-card {
  text-decoration: none;
  display: block;
}

/* 英雄区域 */
.hero-section {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  padding: 60px 0;
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 800px;
  height: 800px;
  background: radial-gradient(circle, rgba(0, 180, 255, 0.1) 0%, transparent 70%);
  border-radius: 50%;
  z-index: -1;
}

.hero-content {
  flex: 1;
  min-width: 300px;
  max-width: 500px;
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  margin-bottom: 20px;
  line-height: 1.2;
  color: var(--text-light);
}

.hero-title .highlight {
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 18px;
  color: var(--text-muted);
  margin-bottom: 30px;
  line-height: 1.6;
}

.hero-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

/* 新增：登录操作按钮组样式 */
.login-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.btn-outline {
  background: transparent;
  border: 2px solid var(--primary-color);
  color: var(--primary-color);
}

.btn-outline:hover {
  background: rgba(0, 180, 255, 0.1);
}

.hero-visual {
  flex: 1;
  min-width: 300px;
  max-width: 500px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.visual-element {
  position: relative;
  width: 300px;
  height: 300px;
}

.glowing-circle {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color));
  box-shadow: var(--border-glow), 0 0 100px rgba(0, 180, 255, 0.2);
  opacity: 0.3;
  animation: pulse 4s ease-in-out infinite;
}

.tech-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
      linear-gradient(45deg, transparent 48%, rgba(0, 180, 255, 0.3) 48%, rgba(0, 180, 255, 0.3) 52%, transparent 52%),
      linear-gradient(-45deg, transparent 48%, rgba(0, 180, 255, 0.3) 48%, rgba(0, 180, 255, 0.3) 52%, transparent 52%);
  background-size: 40px 40px;
  animation: rotate 20s linear infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 0.3; }
  50% { transform: scale(1.05); opacity: 0.4; }
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 功能特点 */
.features-section {
  padding: 80px 0;
  position: relative;
}

.section-title {
  font-size: 36px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 60px;
  color: var(--text-light);
  position: relative;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
  border-radius: 1.5px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.feature-card {
  text-align: center;
  padding: 30px 20px;
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 20px;
  color: var(--primary-color);
}

.feature-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 15px;
  color: var(--text-light);
}

.feature-description {
  color: var(--text-muted);
  line-height: 1.6;
  font-size: 14px;
}

/* 使用流程 */
.process-section {
  padding: 60px 0;
  background: var(--card-bg);
  border-radius: 12px;
  margin: 40px 0;
}

.process-steps {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-around;
  align-items: flex-start;
  gap: 30px;
}

.step {
  flex: 1;
  min-width: 250px;
  text-align: center;
  position: relative;
}

.step-number {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(45deg, var(--primary-color), var(--primary-dark));
  color: var(--text-light);
  font-size: 24px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  box-shadow: 0 0 20px rgba(0, 180, 255, 0.3);
}

.step-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 10px;
  color: var(--text-light);
}

.step-description {
  color: var(--text-muted);
  line-height: 1.6;
}

.step-divider {
  font-size: 32px;
  color: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 20px 0;
  display: none;
}

/* 悬浮CTA按钮 */
.floating-cta {
  position: fixed;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(10, 25, 41, 0.95);
  backdrop-filter: blur(15px);
  border: 1px solid rgba(0, 180, 255, 0.3);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  padding: 20px 30px;
  z-index: 999;
  animation: slideUp 0.5s ease;
  max-width: 400px;
  width: 90%;
}

.cta-content {
  text-align: center;
}

.cta-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--text-light);
}

.cta-description {
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 15px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
    padding: 40px 0;
  }

  .hero-content {
    order: 2;
    margin-top: 30px;
  }

  .hero-title {
    font-size: 36px;
  }

  .hero-visual {
    order: 1;
  }

  .visual-element {
    width: 250px;
    height: 250px;
  }

  .section-title {
    font-size: 28px;
  }

  .process-steps {
    flex-direction: column;
    align-items: center;
  }

  .step-divider {
    display: flex;
    transform: rotate(90deg);
    margin: 10px 0;
  }

  .floating-cta {
    bottom: 80px;
    padding: 15px 20px;
  }

  .login-actions {
    justify-content: center;
  }
}
</style>