<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="hero-left">
        <div class="top-icons">
          <span class="icon">⭐</span>
          <span class="icon">☀️</span>
          <span class="icon">☁️</span>
          <span class="icon">✨</span>
        </div>
        
        <h1 class="title">
          <span class="emoji">🎯</span>
          <span class="brand">Domino</span>
          <span>少儿英语音标学习</span>
        </h1>
        
        <p class="desc">批量导入、高效查询、趣味闯关，让英语学习更快乐</p>
        
        <router-link to="/query" class="btn-start">
          🔍 开始查询
        </router-link>
      </div>

      <div class="hero-right">
        <div class="circle-bg"></div>
        <div class="mascot-wrapper">
          <div class="abc-text">
            <span style="color: #FF6B9D;">A</span><span style="color: #4ECDC4;">B</span><span style="color: #45B7D1;">C</span>
          </div>
          
          <div class="mascot-face-circle">
            <div class="eyes-row">
              <div class="eye-ball"><div class="pupil"></div></div>
              <div class="eye-ball"><div class="pupil"></div></div>
            </div>
            <div class="cheek-l"></div>
            <div class="cheek-r"></div>
            <div class="smile-mouth"></div>
          </div>
          
          <div class="hand-icon left">👋</div>
          <div class="hand-icon right">👍</div>
          <div class="book-icon">📖</div>
          <div class="star-icon">⭐</div>
        </div>
      </div>
    </section>

    <section class="features-area">
      <h2 class="features-title">
        🎯 核心功能
      </h2>
      
      <div class="cards-grid">
        <div class="card-item" @click="handleCardClick('/query')">
          <div class="card-emoji">📁</div>
          <h3>批量导入</h3>
          <p>支持 TXT/CSV 文件批量导入，一次处理多个单词，效率提升数倍</p>
        </div>

        <div class="card-item" @click="handleCardClick('/query')">
          <div class="card-emoji">🔍</div>
          <h3>精准查询</h3>
          <p>区分英式音标和美式音标，提供准确发音参考</p>
        </div>

        <div class="card-item" @click="handleCardClick('/pronunciation')">
          <div class="card-emoji">🔊</div>
          <h3>发音播报</h3>
          <p>AI 发音标准发音，支持反复听练，培养正确语感</p>
        </div>

        <div class="card-item" @click="handleCardClick('/picture-book')">
          <div class="card-emoji">📚</div>
          <h3>绘本处理</h3>
          <p>智能分析绘本内容，提取重点词汇和音标</p>
        </div>

        <div class="card-item" @click="handleCardClick('/favorites')">
          <div class="card-emoji">⭐</div>
          <h3>我的收藏</h3>
          <p>收藏重点单词和音标，随时复习巩固</p>
        </div>

        <div class="card-item" @click="handleCardClick('/history')">
          <div class="card-emoji">📊</div>
          <h3>学习历史</h3>
          <p>记录学习轨迹，追踪进步历程</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'HomeView',
  setup() {
    const router = useRouter()
    
    return {
      router
    }
  },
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
      const userInfo = localStorage.getItem('userInfo')
      this.isLoggedIn = !!token && token !== 'null' && token !== 'undefined' && !!userInfo
    },
    handleStorageChange(e) {
      if (e.key === 'token' || e.key === 'userInfo') {
        this.checkLoginStatus()
      }
    },
    handleCardClick(path) {
      if (!this.isLoggedIn) {
        this.$message.warning('请先登录后再使用此功能')
        this.router.push('/login')
        return
      }
      
      this.router.push(path)
    }
  }
}
</script>

<style scoped>
.home-page {
  background: linear-gradient(180deg, #FFF9F5 0%, #FFF5F7 50%, #FFFBFA 100%);
  min-height: 100vh;
  margin: 0 auto;
  padding: 32px 48px;
}

.hero-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 48px 0 40px;
  display: flex;
  align-items: center;
  gap: 70px;
}

.hero-left {
  flex: 1;
}

.top-icons {
  margin-bottom: 25px;
  font-size: 26px;
  letter-spacing: 8px;
}

.title {
  font-size: 38px;
  font-weight: 800;
  color: #333;
  margin-bottom: 18px;
  line-height: 1.4;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.emoji { font-size: 42px; }

.brand {
  background: linear-gradient(135deg, #FF8C69, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.desc {
  font-size: 15px;
  color: #999;
  line-height: 1.6;
  margin-bottom: 30px;
}

.btn-start {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 32px;
  background: linear-gradient(135deg, #FF8C69, #FFB65F);
  color: white;
  border-radius: 30px;
  text-decoration: none;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(255,140,105,0.35);
  transition: all 0.3s ease;
}

.btn-start:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(255,140,105,0.45);
}

.hero-right {
  width: 380px;
  height: 380px;
  position: relative;
  flex-shrink: 0;
}

.circle-bg {
  position: absolute;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #FFE5DD 0%, #FFF0E8 100%);
  border-radius: 50%;
  box-shadow: 0 8px 30px rgba(255,140,105,0.12);
}

.mascot-wrapper {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 300px;
  height: 300px;
}

.abc-text {
  position: absolute;
  top: 18px;
  left: 28px;
  font-size: 26px;
  font-weight: 900;
  font-family: 'Comic Sans MS', cursive;
  animation: floatAbc 2s ease-in-out infinite;
}

@keyframes floatAbc {
  0%, 100% { transform: translateY(0) rotate(-3deg); }
  50% { transform: translateY(-8px) rotate(3deg); }
}

.mascot-face-circle {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 180px;
  height: 180px;
  background: linear-gradient(135deg, #FFD700 0%, #FFC000 50%, #FFD700 100%);
  border-radius: 50%;
  box-shadow: 
    0 12px 36px rgba(255,192,0,0.45),
    inset 0 -8px 20px rgba(0,0,0,0.08),
    inset 0 8px 20px rgba(255,255,255,0.25);
  animation: pulseMascot 3s ease-in-out infinite;
}

@keyframes pulseMascot {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.05); }
}

.eyes-row {
  position: absolute;
  top: 35px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 28px;
}

.eye-ball {
  width: 46px;
  height: 52px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 3px 10px rgba(0,0,0,0.12);
  border: 3px solid #FFA500;
  animation: blinkEye 4s ease-in-out infinite;
}

.pupil {
  width: 28px;
  height: 28px;
  background: radial-gradient(circle at 35% 35%, #333, #000);
  border-radius: 50%;
  position: relative;
}

.pupil::after {
  content: '';
  position: absolute;
  top: 6px;
  right: 7px;
  width: 9px;
  height: 9px;
  background: white;
  border-radius: 50%;
}

@keyframes blinkEye {
  0%, 92%, 100% { transform: scaleY(1); }
  96% { transform: scaleY(0.15); }
}

.cheek-l,
.cheek-r {
  position: absolute;
  width: 24px;
  height: 14px;
  background: radial-gradient(ellipse, rgba(255,150,150,0.75), transparent);
  border-radius: 50%;
  top: 90px;
}

.cheek-l { left: 40px; }
.cheek-r { right: 40px; }

.smile-mouth {
  position: absolute;
  bottom: 22px;
  left: 50%;
  transform: translateX(-50%);
  width: 46px;
  height: 32px;
  background: #FF6B6B;
  border-radius: 0 0 46px 46px;
  border: 3px solid #CC5555;
  border-top: none;
  animation: mouthMove 2s ease-in-out infinite;
}

@keyframes mouthMove {
  0%, 100% { height: 32px; }
  50% { height: 38px; }
}

.hand-icon {
  position: absolute;
  top: 58%;
  font-size: 40px;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.1));
  z-index: 5;
}

.hand-icon.left {
  left: -28px;
  animation: waveLeft 3s ease-in-out infinite;
}

.hand-icon.right {
  right: -28px;
  animation: waveRight 3s ease-in-out infinite;
  animation-delay: 0.5s;
}

@keyframes waveLeft {
  0%, 100% { transform: translateY(0) rotate(25deg); }
  50% { transform: translateY(-10px) rotate(35deg); }
}

@keyframes waveRight {
  0%, 100% { transform: translateY(0) rotate(-25deg); }
  50% { transform: translateY(-10px) rotate(-15deg); }
}

.book-icon {
  position: absolute;
  bottom: 16px;
  left: -14px;
  font-size: 44px;
  animation: bounceBook 2.5s ease-in-out infinite;
}

@keyframes bounceBook {
  0%, 100% { transform: translateY(0) rotate(-8deg); }
  50% { transform: translateY(-12px) rotate(8deg); }
}

.star-icon {
  position: absolute;
  top: 10px;
  right: 14px;
  font-size: 38px;
  animation: spinStar 3s ease-in-out infinite;
}

@keyframes spinStar {
  0%, 100% { transform: rotate(0deg) scale(1); }
  50% { transform: rotate(180deg) scale(1.2); }
}

.features-area {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 0 60px;
}

.features-title {
  text-align: center;
  font-size: 30px;
  font-weight: 800;
  color: #333;
  margin-bottom: 45px;
  position: relative;
  padding-bottom: 15px;
}

.features-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 56px;
  height: 4px;
  background: linear-gradient(90deg, #FF8C69, #FFB65F);
  border-radius: 2px;
}

.cards-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 28px;
}

.card-item {
  background: white;
  border-radius: 22px;
  padding: 38px 26px;
  text-align: center;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  box-shadow: 0 4px 14px rgba(0,0,0,0.04);
  text-decoration: none;
  color: inherit;
  display: block;
}

.card-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 10px 32px rgba(255,140,105,0.13);
  border-color: rgba(255,140,105,0.13);
}

.card-emoji {
  font-size: 58px;
  margin-bottom: 18px;
}

.card-item h3 {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin-bottom: 10px;
}

.card-item p {
  font-size: 13px;
  color: #999;
  line-height: 1.8;
}

@media (max-width: 1024px) {
  .home-page {
    padding: 24px;
  }
  
  .hero-section {
    flex-direction: column;
    text-align: center;
    gap: 40px;
  }
  
  .title {
    justify-content: center;
    font-size: 34px;
  }
  
  .cards-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .hero-right {
    width: 320px;
    height: 320px;
  }
  
  .mascot-wrapper {
    width: 260px;
    height: 260px;
  }
  
  .mascot-face-circle {
    width: 160px;
    height: 160px;
  }
}

@media (max-width: 768px) {
  .home-page {
    padding: 20px 16px;
  }
  
  .hero-section {
    padding: 30px 0 30px;
  }
  
  .title {
    font-size: 26px;
  }
  
  .desc {
    font-size: 14px;
  }
  
  .hero-right {
    width: 260px;
    height: 260px;
  }
  
  .mascot-wrapper {
    width: 220px;
    height: 220px;
  }
  
  .mascot-face-circle {
    width: 140px;
    height: 140px;
  }
  
  .cards-grid {
    grid-template-columns: 1fr;
  }
}
</style>
