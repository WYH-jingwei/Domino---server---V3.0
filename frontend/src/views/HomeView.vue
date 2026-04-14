<template>
  <div class="home-page">
    <!-- 顶部装饰 -->
    <div class="top-decorations">
      <span class="deco-item star">⭐</span>
      <span class="deco-item sun">☀️</span>
      <span class="deco-item cloud">☁️</span>
      <span class="deco-item sparkle">✨</span>
      <span class="deco-item cloud2">☁️</span>
    </div>

    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-left">
        <h1 class="hero-title">让孩子轻松掌握英语发音</h1>
        <p class="hero-subtitle">支持批量导入 / AI 发音 / 趣味闯关</p>
        <div class="hero-buttons">
          <router-link to="/query" class="btn btn-primary">
            🚀 立即开始学习
          </router-link>
          <button class="btn btn-secondary" @click="$router.push('/query')">
            📁 导入单词
          </button>
        </div>
      </div>

      <div class="hero-right">
        <!-- 吉祥物区域 -->
        <div class="mascot-area">
          <!-- ABC 字母 -->
          <div class="abc-badge">
            <span class="abc-a">A</span><span class="abc-b">B</span><span class="abc-c">C</span>
          </div>

          <!-- 黄色卡通形象 -->
          <div class="mascot-body">
            <div class="mascot-face">
              <div class="eyes">
                <div class="eye left"><div class="eyeball"></div></div>
                <div class="eye right"><div class="eyeball"></div></div>
              </div>
              <div class="blush left"></div>
              <div class="blush right"></div>
              <div class="mouth"></div>
            </div>
            <!-- 小翅膀 -->
            <div class="wing left-wing">👋</div>
            <div class="wing right-wing">👍</div>
            <!-- 音标符号 -->
            <div class="phonetic-badge">/æ/</div>
          </div>

          <!-- 书本和星星 -->
          <div class="book-icon">📚</div>
          <div class="star-icon">⭐</div>
        </div>
      </div>
    </section>

    <!-- 流程步骤条 -->
    <section class="process-bar">
      <div class="process-step">
        <span class="step-icon">📂</span>
        <span class="step-text">导入单词</span>
      </div>
      <span class="arrow">></span>
      <div class="process-step">
        <span class="step-icon phonetic">/æ/</span>
        <span class="step-text">查音标</span>
      </div>
      <span class="arrow">></span>
      <div class="process-step">
        <span class="step-icon sound">🔊</span>
        <span class="step-text">听发音</span>
      </div>
    </section>

    <!-- 核心功能 -->
    <section class="features-section">
      <h2 class="section-title">
        <span class="fire-icon">🔥</span> 核心功能
      </h2>
      <div class="features-grid">
        <div class="feature-card">
          <div class="card-icon">📁</div>
          <h3 class="card-title">批量导入</h3>
          <p class="card-desc">支持 TXT/CSV 文件批量导入，一次处理多个单词</p>
        </div>
        <div class="feature-card">
          <div class="card-icon">🔍</div>
          <h3 class="card-title">音标查询</h3>
          <p class="card-desc">精准查询英式美式音标，高效学习</p>
        </div>
        <div class="feature-card">
          <div class="card-icon">🔊</div>
          <h3 class="card-title">发音播报</h3>
          <p class="card-desc">AI 发音标准发音反复听练</p>
        </div>
        <div class="feature-card">
          <div class="card-icon">🎮</div>
          <h3 class="card-title">趣味练习</h3>
          <p class="card-desc">趣味闯关式练习，用游戏方式学音标</p>
        </div>
      </div>
    </section>

    <!-- 适用人群 -->
    <section class="audience-section">
      <h2 class="audience-title">
        <span class="fire-icon">🔥</span> 适用于小学生 / 辅导家长 / 英语老师
      </h2>
      
      <div class="audience-process">
        <div class="ap-step">
          <span class="ap-icon">📂</span>
          <span class="ap-text">导入单词</span>
        </div>
        <span class="ap-arrow">></span>
        <div class="ap-step phonetics">
          <span class="ph-symbol">/æ/</span>
          <span class="ph-symbol">/eɪ/</span>
          <span class="ph-symbol">/ɪ/</span>
        </div>
        <span class="ap-arrow">></span>
        <div class="ap-step">
          <span class="ap-icon">🔊</span>
          <span class="ap-text">听发音</span>
        </div>
      </div>

      <div class="demo-cards">
        <div class="demo-card import-demo">
          <div class="demo-books">📚</div>
          <h4>批量导入</h4>
          <p>支持 TXT/CSV 文件批量导入<br>一次处理多个单词</p>
        </div>
        
        <div class="demo-card query-demo">
          <div class="word-cards">
            <span class="wc-word">cat</span>
            <span class="wc-word">dog</span>
          </div>
          <h4>发音查询</h4>
          <p>给任意单词查音标<br>助力高效学习</p>
        </div>

        <div class="demo-card mascot-demo">
          <div class="mini-mascot">
            <div class="mm-face">
              <div class="mm-eyes">👀</div>
              <div class="mm-mouth">😊</div>
            </div>
          </div>
          <div class="demo-bubbles">
            <span class="bubble">apple</span>
            <span class="bubble">banana</span>
          </div>
        </div>
      </div>

      <div class="example-words">
        <div class="example-item">
          <span class="ex-emoji">🍎</span>
          <span class="ex-word">apple</span>
          <span class="ex-phonetic">/æp.al/</span>
          <span class="ex-sound">🔊</span>
        </div>
        <div class="example-item">
          <span class="ex-emoji">🍌</span>
          <span class="ex-word">banana</span>
          <span class="ex-phonetic">/banan.a/</span>
          <span class="ex-sound">🔊</span>
        </div>
      </div>

      <div class="bottom-process">
        <div class="bp-step active">
          <span class="bp-num">1.</span>
          <span class="bp-text">守动单询</span>
        </div>
        <span class="bp-arrow">></span>
        <div class="bp-step">
          <span class="bp-num">2</span>
          <span class="bp-text">查音标</span>
        </div>
        <span class="bp-arrow">></span>
        <div class="bp-step">
          <span class="bp-icon">🔊</span>
          <span class="bp-text">听发音</span>
        </div>
      </div>
    </section>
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
    window.addEventListener('storage', this.handleStorageChange)
  },
  beforeUnmount() {
    window.removeEventListener('storage', this.handleStorageChange)
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token')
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
/* 页面容器 */
.home-page {
  background: linear-gradient(180deg, #FFF9F5 0%, #FFF5F7 50%, #FFFBFA 100%);
  min-height: 100vh;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

/* 顶部装饰 */
.top-decorations {
  position: absolute;
  top: 10px;
  left: 40px;
  display: flex;
  gap: 12px;
  z-index: 1;
}

.deco-item {
  font-size: 24px;
  animation: decoFloat 3s ease-in-out infinite;
}

.deco-item.sun { animation-delay: 0.3s; }
.deco-item.cloud { animation-delay: 0.6s; }
.deco-item.sparkle { animation-delay: 0.9s; }
.deco-item.cloud2 { animation-delay: 1.2s; }

@keyframes decoFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

/* Hero 区域 */
.hero-section {
  max-width: 1200px;
  margin: 60px auto 30px;
  padding: 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 60px;
  position: relative;
}

.hero-left {
  flex: 1;
  max-width: 520px;
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  color: #FF8C69;
  margin-bottom: 16px;
  line-height: 1.3;
  letter-spacing: -0.5px;
}

.hero-subtitle {
  font-size: 18px;
  color: #999;
  margin-bottom: 32px;
  letter-spacing: 0.5px;
}

.hero-buttons {
  display: flex;
  gap: 16px;
  align-items: center;
}

.btn {
  padding: 14px 32px;
  border-radius: 32px;
  font-size: 17px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  text-decoration: none;
  border: none;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.btn-primary {
  background: linear-gradient(135deg, #FF8C69, #FFB65F);
  color: white;
  box-shadow: 0 4px 16px rgba(255,140,105,0.35);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(255,140,105,0.45);
}

.btn-secondary {
  background: white;
  color: #FF8C69;
  border: 2px solid #FFE5DD;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.btn-secondary:hover {
  background: #FFF9F5;
  border-color: #FFD4C4;
}

/* Hero 右侧吉祥物区域 */
.hero-right {
  flex-shrink: 0;
  width: 380px;
  height: 340px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mascot-area {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ABC 徽章 */
.abc-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  font-size: 28px;
  font-weight: 900;
  font-family: 'Comic Sans MS', cursive;
  display: flex;
  gap: 2px;
  animation: abcFloat 2s ease-in-out infinite;
}

.abc-a { color: #FF6B9D; }
.abc-b { color: #4ECDC4; }
.abc-c { color: #45B7D1; }

@keyframes abcFloat {
  0%, 100% { transform: translateY(0) rotate(-3deg); }
  50% { transform: translateY(-8px) rotate(3deg); }
}

/* 吉祥物身体 */
.mascot-body {
  position: relative;
  width: 180px;
  height: 180px;
  background: linear-gradient(135deg, #FFD700 0%, #FFC000 50%, #FFD700 100%);
  border-radius: 50%;
  box-shadow: 
    0 12px 36px rgba(255,192,0,0.45),
    inset 0 -8px 20px rgba(0,0,0,0.08),
    inset 0 8px 20px rgba(255,255,255,0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: mascotPulse 3s ease-in-out infinite;
}

@keyframes mascotPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.04); }
}

.mascot-face {
  position: relative;
  width: 140px;
  height: 130px;
}

.eyes {
  display: flex;
  gap: 26px;
  position: absolute;
  top: 30px;
  left: 50%;
  transform: translateX(-50%);
}

.eye {
  width: 44px;
  height: 50px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 3px 10px rgba(0,0,0,0.15);
  border: 3px solid #FFA500;
  overflow: hidden;
  animation: blink 4s ease-in-out infinite;
}

.eyeball {
  width: 26px;
  height: 26px;
  background: radial-gradient(circle at 35% 35%, #333, #000);
  border-radius: 50%;
  position: relative;
}

.eyeball::after {
  content: '';
  position: absolute;
  top: 5px;
  right: 6px;
  width: 9px;
  height: 9px;
  background: white;
  border-radius: 50%;
}

@keyframes blink {
  0%, 92%, 100% { transform: scaleY(1); }
  96% { transform: scaleY(0.15); }
}

.blush {
  position: absolute;
  width: 22px;
  height: 13px;
  background: radial-gradient(ellipse, rgba(255,150,150,0.75), transparent);
  border-radius: 50%;
  top: 85px;
}

.blush.left { left: 38px; }
.blush.right { right: 38px; }

.mouth {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  width: 42px;
  height: 28px;
  background: #FF6B6B;
  border-radius: 0 0 42px 42px;
  border: 3px solid #CC5555;
  border-top: none;
  animation: mouthTalk 2s ease-in-out infinite;
}

@keyframes mouthTalk {
  0%, 100% { height: 28px; }
  50% { height: 34px; }
}

/* 小翅膀 */
.wing {
  position: absolute;
  top: 55%;
  font-size: 38px;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.1));
  z-index: 5;
}

.wing.left-wing { 
  left: -25px; 
  animation: wingWaveLeft 3s ease-in-out infinite;
}

.wing.right-wing { 
  right: -25px; 
  animation: wingWaveRight 3s ease-in-out infinite;
  animation-delay: 0.5s;
}

@keyframes wingWaveLeft {
  0%, 100% { transform: translateY(0) rotate(25deg); }
  50% { transform: translateY(-8px) rotate(35deg); }
}

@keyframes wingWaveRight {
  0%, 100% { transform: translateY(0) rotate(-25deg); }
  50% { transform: translateY(-8px) rotate(-15deg); }
}

.phonetic-badge {
  position: absolute;
  right: -20px;
  bottom: 30px;
  font-size: 22px;
  font-weight: bold;
  color: #66BBCC;
  background: white;
  padding: 6px 14px;
  border-radius: 16px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.08);
  animation: phFloat 2s ease-in-out infinite;
}

@keyframes phFloat {
  0%, 100% { transform: translateY(0) rotate(-5deg); }
  50% { transform: translateY(-10px) rotate(5deg); }
}

.book-icon {
  position: absolute;
  bottom: 10px;
  left: -10px;
  font-size: 42px;
  animation: bookBounce 2.5s ease-in-out infinite;
}

@keyframes bookBounce {
  0%, 100% { transform: translateY(0) rotate(-8deg); }
  50% { transform: translateY(-10px) rotate(8deg); }
}

.star-icon {
  position: absolute;
  top: 5px;
  right: 5px;
  font-size: 36px;
  animation: starSpin 3s ease-in-out infinite;
}

@keyframes starSpin {
  0%, 100% { transform: rotate(0deg) scale(1); }
  50% { transform: rotate(180deg) scale(1.15); }
}

/* 流程步骤条 */
.process-bar {
  max-width: 720px;
  margin: 0 auto 50px;
  background: white;
  border-radius: 20px;
  padding: 20px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.05);
}

.process-step {
  display: flex;
  align-items: center;
  gap: 10px;
}

.step-icon {
  font-size: 26px;
}

.step-icon.phonetic {
  font-size: 20px;
  font-weight: bold;
  color: #66BBCC;
  background: #F0F9FF;
  padding: 4px 10px;
  border-radius: 10px;
}

.step-icon.sound {
  color: #FF8C69;
}

.step-text {
  font-size: 16px;
  font-weight: 600;
  color: #555;
}

.arrow {
  color: #CCC;
  font-size: 20px;
  font-weight: bold;
}

/* 核心功能区 */
.features-section {
  max-width: 1100px;
  margin: 0 auto 50px;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 30px;
  font-weight: 700;
  color: #FF8C69;
  margin-bottom: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.fire-icon {
  font-size: 28px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.feature-card {
  background: white;
  border-radius: 20px;
  padding: 28px 20px;
  text-align: center;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  box-shadow: 0 3px 12px rgba(0,0,0,0.04);
}

.feature-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 10px 28px rgba(255,140,105,0.15);
  border-color: rgba(255,140,105,0.15);
}

.card-icon {
  font-size: 46px;
  margin-bottom: 14px;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
}

.card-desc {
  font-size: 13px;
  color: #999;
  line-height: 1.6;
}

/* 适用人群区域 */
.audience-section {
  max-width: 1100px;
  margin: 0 auto 60px;
  padding: 0 20px;
}

.audience-title {
  text-align: center;
  font-size: 26px;
  font-weight: 700;
  color: #FF8C69;
  margin-bottom: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.audience-process {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  background: white;
  border-radius: 18px;
  padding: 18px 30px;
  margin-bottom: 28px;
  box-shadow: 0 3px 12px rgba(0,0,0,0.04);
}

.ap-step {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #555;
}

.ap-step.phonetics {
  display: flex;
  gap: 6px;
}

.ph-symbol {
  font-weight: bold;
  color: #66BBCC;
  background: #F0F9FF;
  padding: 4px 10px;
  border-radius: 10px;
  font-size: 15px;
}

.ap-arrow {
  color: #DDD;
  font-weight: bold;
}

/* 演示卡片 */
.demo-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 28px;
}

.demo-card {
  background: white;
  border-radius: 18px;
  padding: 28px 20px;
  text-align: center;
  box-shadow: 0 3px 12px rgba(0,0,0,0.04);
}

.demo-books {
  font-size: 52px;
  margin-bottom: 12px;
}

.word-cards {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;
}

.wc-word {
  background: white;
  border: 2px solid #EEE;
  border-radius: 10px;
  padding: 8px 16px;
  font-size: 18px;
  font-weight: 700;
  color: #555;
  box-shadow: 0 2px 6px rgba(0,0,0,0.06);
}

.demo-card h4 {
  font-size: 17px;
  font-weight: 700;
  color: #333;
  margin-bottom: 8px;
}

.demo-card p {
  font-size: 13px;
  color: #AAA;
  line-height: 1.6;
}

.mini-mascot {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #FFD700, #FFC000);
  border-radius: 50%;
  margin: 0 auto 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 18px rgba(255,192,0,0.35);
}

.mm-face {
  font-size: 32px;
}

.mm-eyes { font-size: 20px; }
.mm-mouth { font-size: 22px; }

.demo-bubbles {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 8px;
}

.bubble {
  background: white;
  border: 2px solid #FFE5DD;
  border-radius: 12px;
  padding: 5px 12px;
  font-size: 13px;
  font-weight: 600;
  color: #FF8C69;
}

/* 示例单词 */
.example-words {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 28px;
}

.example-item {
  display: flex;
  align-items: center;
  gap: 10px;
  background: white;
  border-radius: 16px;
  padding: 14px 24px;
  box-shadow: 0 3px 10px rgba(0,0,0,0.04);
}

.ex-emoji { font-size: 28px; }
.ex-word {
  font-size: 18px;
  font-weight: 700;
  color: #333;
}
.ex-phonetic {
  font-size: 16px;
  color: #66BBCC;
  font-weight: 600;
}
.ex-sound {
  font-size: 20px;
  cursor: pointer;
}

/* 底部流程 */
.bottom-process {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  background: white;
  border-radius: 18px;
  padding: 18px 30px;
  box-shadow: 0 3px 12px rgba(0,0,0,0.04);
}

.bp-step {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #888;
}

.bp-step.active {
  color: #FF8C69;
}

.bp-num {
  font-weight: 800;
}

.bp-icon { font-size: 20px; }
.bp-text { color: inherit; }
.bp-arrow { color: #DDD; font-weight: bold; }

/* 响应式 */
@media (max-width: 1024px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .demo-cards {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
    padding: 30px 20px;
  }
  
  .hero-left { max-width: 100%; }
  
  .hero-buttons {
    justify-content: center;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .hero-right {
    width: 280px;
    height: 260px;
  }
  
  .mascot-body {
    width: 140px;
    height: 140px;
  }
}
</style>
