<template>
  <div class="challenge-page">
    <div class="cute-bg-decorations">
      <span class="deco-item" style="top: 5%; left: 3%;">🎮</span>
      <span class="deco-item" style="top: 8%; right: 5%;">🏆</span>
      <span class="deco-item" style="bottom: 15%; left: 8%;">⭐</span>
      <span class="deco-item" style="bottom: 10%; right: 10%;">🎯</span>
    </div>

    <!-- 开始界面 -->
    <div v-if="!quizStarted && !showResult" class="start-screen">
      <h1 class="page-title">🎮 音标闯关大挑战</h1>
      <p class="page-subtitle">测试你的音标知识，赢取积分奖励！</p>

      <!-- 难度选择 -->
      <div class="difficulty-selector">
        <h3 class="selector-title">选择难度</h3>
        <div class="difficulty-options">
          <button 
            :class="['diff-btn', { active: selectedDifficulty === 1 }]"
            @click="selectedDifficulty = 1">
            <span class="diff-emoji">🌟</span>
            <span class="diff-name">简单</span>
            <span class="diff-desc">基础音标</span>
          </button>
          <button 
            :class="['diff-btn', { active: selectedDifficulty === 2 }]"
            @click="selectedDifficulty = 2">
            <span class="diff-emoji">⭐</span>
            <span class="diff-name">中等</span>
            <span class="diff-desc">进阶挑战</span>
          </button>
          <button 
            :class="['diff-btn', { active: selectedDifficulty === 3 }]"
            @click="selectedDifficulty = 3">
            <span class="diff-emoji">🌠</span>
            <span class="diff-name">困难</span>
            <span class="diff-desc">高手对决</span>
          </button>
        </div>
      </div>

      <!-- 题目数量选择 -->
      <div class="count-selector">
        <label>题目数量：</label>
        <select v-model.number="questionCount" class="count-select">
          <option :value="3">3 题</option>
          <option :value="5">5 题</option>
          <option :value="8">8 题</option>
          <option :value="10">10 题</option>
        </select>
      </div>

      <button @click="startQuiz" class="start-btn">
        🚀 开始挑战
      </button>

      <!-- 历史统计 -->
      <div v-if="stats.totalAttempts > 0" class="history-stats">
        <h4>📊 我的历史成绩</h4>
        <div class="stats-grid">
          <div class="stat-box">
            <span class="stat-value">{{ stats.totalAttempts }}</span>
            <span class="stat-label">总答题数</span>
          </div>
          <div class="stat-box correct">
            <span class="stat-value">{{ stats.correctAnswers }}</span>
            <span class="stat-label">答对题数</span>
          </div>
          <div class="stat-box points">
            <span class="stat-value">{{ stats.totalPoints }}</span>
            <span class="stat-label">获得积分</span>
          </div>
          <div class="stat-box accuracy">
            <span class="stat-value">{{ stats.accuracy }}%</span>
            <span class="stat-label">正确率</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 答题界面 -->
    <div v-if="quizStarted && !showResult" class="quiz-screen">
      <!-- 进度条 -->
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
        <span class="progress-text">{{ currentQuestionIndex + 1 }} / {{ questions.length }}</span>
      </div>

      <!-- 题目卡片 -->
      <transition name="question-fade" mode="out-in">
        <div v-if="currentQuestion" :key="currentQuestion.id" class="question-card">
          <!-- 题目类型标签 -->
          <div class="question-type-badge" :class="currentQuestion.questionType">
            {{ getQuestionTypeName(currentQuestion.questionType) }}
          </div>

          <!-- 题干区域 -->
          <div class="question-body">
            <!-- 音标选择题：显示单词，选音标 -->
            <div v-if="currentQuestion.questionType === 'phonetic_select'" class="phonetic-question">
              <div class="word-display">{{ currentQuestion.word }}</div>
              <p class="question-prompt">请选择正确的音标：</p>
              <div class="phonetic-hint">
                <span>UK: {{ currentQuestion.ukPhonetic }}</span>
                <span>US: {{ currentQuestion.usPhonetic }}</span>
              </div>
            </div>

            <!-- 单词选择题：显示音标，选单词 -->
            <div v-else-if="currentQuestion.questionType === 'word_select'" class="word-question">
              <div class="phonetic-display">{{ currentQuestion.ukPhonetic || currentQuestion.usPhonetic }}</div>
              <p class="question-prompt">这个音标对应哪个单词？</p>
            </div>

            <!-- 发音匹配题：只显示音标，选单词（听音选词） -->
            <div v-else-if="currentQuestion.questionType === 'pronunciation_match'" class="pronunciation-question">
              <div class="phonetic-display-large">{{ currentQuestion.ukPhonetic || currentQuestion.usPhonetic }}</div>
              <p class="question-prompt">🎧 听音选词：这个发音对应哪个单词？</p>
              <button @click="playPronunciation(currentQuestion)" class="play-btn">
                🔊 播放发音
              </button>
            </div>
          </div>

          <!-- 选项列表 -->
          <div class="options-list">
            <button 
              v-for="(opt, idx) in getOptions()" 
              :key="idx"
              :class="['option-btn', {
                selected: selectedAnswer === opt,
                correct: showAnswer && opt === currentQuestion.correctAnswer,
                wrong: showAnswer && selectedAnswer === opt && opt !== currentQuestion.correctAnswer
              }]"
              @click="selectOption(opt)"
              :disabled="showAnswer">
              <span class="option-label">{{ ['A', 'B', 'C', 'D'][idx] }}</span>
              <span class="option-text">{{ opt }}</span>
              <span v-if="showAnswer && opt === currentQuestion.correctAnswer" class="option-icon correct-icon">✅</span>
              <span v-if="showAnswer && selectedAnswer === opt && opt !== currentQuestion.correctAnswer" class="option-icon wrong-icon">❌</span>
            </button>
          </div>

          <!-- 答案反馈 -->
          <div v-if="showAnswer" class="answer-feedback" :class="isCorrect ? 'correct' : 'wrong'">
            <div class="feedback-icon">{{ isCorrect ? '🎉' : '😅' }}</div>
            <div class="feedback-text">
              <strong>{{ isCorrect ? '回答正确！' : '回答错误' }}</strong>
              <p v-if="!isCorrect">正确答案是：<strong>{{ currentQuestion.correctAnswer }}</strong></p>
              <p class="points-info">+{{ currentPointsEarned }} 积分</p>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <button 
              v-if="!showAnswer" 
              class="submit-btn" 
              :disabled="!selectedAnswer"
              @click="submitAnswer()">
              提交答案
            </button>
            <button 
              v-else 
              class="next-btn" 
              @click="nextQuestion()">
              {{ isLastQuestion ? '查看结果' : '下一题' }}
            </button>
          </div>
        </div>
      </transition>
    </div>

    <!-- 结果界面 -->
    <div v-if="showResult" class="result-screen">
      <h2 class="result-title">🏆 挑战完成！</h2>
      
      <div class="result-card">
        <div class="score-circle" :class="getScoreClass()">
          <span class="score-number">{{ correctCount }}</span>
          <span class="score-total">/ {{ questions.length }}</span>
        </div>

        <div class="result-details">
          <div class="result-row">
            <span class="result-label">正确率</span>
            <span class="result-value">{{ accuracy }}%</span>
          </div>
          <div class="result-row">
            <span class="result-label">获得积分</span>
            <span class="result-value points">+{{ totalPointsEarned }} 🌟</span>
          </div>
          <div class="result-row">
            <span class="result-label">用时</span>
            <span class="result-value">{{ formatTime(timeUsed) }}</span>
          </div>
        </div>

        <div class="result-message">
          {{ getResultMessage() }}
        </div>
      </div>

      <div class="result-actions">
        <button @click="restartQuiz" class="restart-btn">
          🔄 再来一局
        </button>
        <router-link to="/rewards" class="view-rewards-btn">
          🎁 查看积分
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchQuizQuestions, submitQuizAnswer, fetchQuizStats } from '../api.js'

const router = useRouter()

// 状态管理
const quizStarted = ref(false)
const showResult = ref(false)
const questions = ref([])
const currentQuestionIndex = ref(0)
const selectedAnswer = ref(null)
const showAnswer = ref(false)
const isCorrect = ref(false)
const currentPointsEarned = ref(0)

// 配置
const selectedDifficulty = ref(1)
const questionCount = ref(5)

// 统计
const stats = ref({
  totalAttempts: 0,
  correctAnswers: 0,
  totalPoints: 0,
  accuracy: 0
})
const correctCount = ref(0)
const totalPointsEarned = ref(0)
const timeUsed = ref(0)
let startTime = null

// 计算属性
const currentQuestion = computed(() => questions.value[currentQuestionIndex.value] || null)
const progressPercent = computed(() => ((currentQuestionIndex.value + (showAnswer.value ? 1 : 0)) / questions.value.length) * 100)
const isLastQuestion = computed(() => currentQuestionIndex.value >= questions.value.length - 1)
const accuracy = computed(() => questions.value.length > 0 ? Math.round((correctCount.value / questions.value.length) * 100) : 0)

onMounted(async () => {
  await loadStats()
})

async function loadStats() {
  try {
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      const userId = JSON.parse(userInfoStr).id
      const res = await fetchQuizStats(userId)
      stats.value = res
    }
  } catch (e) {
    console.error('加载统计数据失败:', e)
  }
}

function getQuestionTypeName(type) {
  const names = {
    'phonetic_select': '🔤 音标选择',
    'word_select': '📝 单词选择',
    'pronunciation_match': '🔊 发音匹配'
  }
  return names[type] || '❓ 知识问答'
}

function getOptions() {
  if (!currentQuestion.value) return []
  const q = currentQuestion.value
  return [q.optionA, q.optionB, q.optionC, q.optionD].filter(Boolean)
}

function selectOption(option) {
  if (!showAnswer.value) {
    selectedAnswer.value = option
  }
}

async function submitAnswer() {
  if (!selectedAnswer.value) return
  
  const userInfoStr = localStorage.getItem('userInfo')
  if (!userInfoStr) {
    router.push('/login')
    return
  }
  
  const userId = JSON.parse(userInfoStr).id
  
  try {
    const res = await submitQuizAnswer(userId, currentQuestion.value.id, selectedAnswer.value)
    isCorrect.value = res.correct
    currentPointsEarned.value = res.pointsEarned
    
    if (isCorrect.value) {
      correctCount.value++
      totalPointsEarned.value += res.pointsEarned
    }
    
    showAnswer.value = true
  } catch (e) {
    console.error('提交答案失败:', e)
  }
}

function nextQuestion() {
  if (isLastQuestion.value) {
    finishQuiz()
  } else {
    currentQuestionIndex.value++
    selectedAnswer.value = null
    showAnswer.value = false
    isCorrect.value = false
    currentPointsEarned.value = 0
  }
}

function finishQuiz() {
  timeUsed.value = Date.now() - startTime
  showResult.value = true
  quizStarted.value = false
  loadStats()
  
  // 发放闯关奖励
  import('../../reward/rewardUtils.js').then(({ grantUserReward, refreshPoints }) => {
    grantUserReward('srs_review', `quiz_${Date.now()}`).then(() => {
      refreshPoints()
    })
  })
}

async function startQuiz() {
  const userInfoStr = localStorage.getItem('userInfo')
  if (!userInfoStr) {
    router.push('/login')
    return
  }
  
  try {
    const res = await fetchQuizQuestions(questionCount.value, selectedDifficulty.value)
    questions.value = res.questions || []
    
    if (questions.value.length > 0) {
      quizStarted.value = true
      showResult.value = false
      currentQuestionIndex.value = 0
      correctCount.value = 0
      totalPointsEarned.value = 0
      startTime = Date.now()
    } else {
        alert('暂无题目，请稍后再试！')
    }
  } catch (e) {
    console.error('获取题目失败:', e)
    alert('获取题目失败，请检查网络连接')
  }
}

function restartQuiz() {
  showResult.value = false
  startQuiz()
}

function playPronunciation(question) {
  if ('speechSynthesis' in window) {
    const utterance = new SpeechSynthesisUtterance(question.word)
    utterance.lang = 'en-US'
    utterance.rate = 0.8
    speechSynthesis.speak(utterance)
  }
}

function formatTime(ms) {
  const seconds = Math.floor(ms / 1000)
  const minutes = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${minutes}分${secs}秒`
}

function getScoreClass() {
  if (accuracy.value >= 80) return 'excellent'
  if (accuracy.value >= 60) return 'good'
  if (accuracy.value >= 40) return 'average'
  return 'need-practice'
}

function getResultMessage() {
  if (accuracy.value >= 90) return '🌟 太棒了！你是音标大师！'
  if (accuracy.value >= 70) return '👍 很不错！继续保持！'
  if (accuracy.value >= 50) return '💪 还可以，继续努力！'
  return '📚 多练习就会进步的！'
}
</script>

<style scoped>
.challenge-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 32px 24px;
  position: relative;
  min-height: calc(100vh - 200px);
}

.cute-bg-decorations {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.deco-item {
  position: absolute;
  font-size: 32px;
  opacity: 0.6;
  animation: floatDeco 3s ease-in-out infinite;
}
.deco-item:nth-child(odd) { animation-delay: 0.5s; }
.deco-item:nth-child(even) { animation-delay: 1s; }

@keyframes floatDeco {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-15px) rotate(10deg); }
}

/* 开始界面 */
.start-screen {
  text-align: center;
  position: relative;
  z-index: 1;
}

.page-title {
  font-size: 38px;
  font-weight: 900;
  background: linear-gradient(135deg, #FF6B6B, #FF8E53, #FFA726);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 12px;
}

.page-subtitle {
  font-size: 16px;
  color: #666;
  margin-bottom: 40px;
}

.difficulty-selector {
  margin-bottom: 30px;
}

.selector-title {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin-bottom: 16px;
}

.difficulty-options {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

.diff-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 24px;
  border: 2px solid #E0E0E0;
  border-radius: 16px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 120px;
}

.diff-btn:hover {
  border-color: #FF8E53;
  box-shadow: 0 4px 12px rgba(255,142,83,0.15);
  transform: translateY(-4px);
}

.diff-btn.active {
  border-color: #FF8E53;
  background: linear-gradient(135deg, #FFF5F0, #FFE8DD);
  box-shadow: 0 4px 16px rgba(255,142,83,0.25);
}

.diff-emoji {
  font-size: 36px;
}

.diff-name {
  font-size: 16px;
  font-weight: 700;
  color: #333;
}

.diff-desc {
  font-size: 13px;
  color: #999;
}

.count-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 30px;
  font-size: 16px;
  color: #555;
}

.count-select {
  padding: 10px 20px;
  border-radius: 10px;
  border: 2px solid #E0E0E0;
  font-size: 16px;
  cursor: pointer;
  outline: none;
}

.start-btn {
  padding: 16px 48px;
  font-size: 20px;
  font-weight: 700;
  color: white;
  background: linear-gradient(135deg, #FF6B6B, #FF8E53);
  border: none;
  border-radius: 28px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 6px 20px rgba(255,107,107,0.35);
}

.start-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 26px rgba(255,107,107,0.45);
}

/* 历史统计 */
.history-stats {
  margin-top: 40px;
  padding: 24px;
  background: linear-gradient(135deg, #F8F9FA, #FFF);
  border-radius: 20px;
  border: 1px solid #E8E8E8;
}

.history-stats h4 {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  margin-bottom: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-box {
  padding: 16px;
  background: white;
  border-radius: 14px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.stat-box .stat-value {
  display: block;
  font-size: 28px;
  font-weight: 900;
  color: #333;
}

.stat-box .stat-label {
  font-size: 13px;
  color: #888;
  margin-top: 4px;
}

.stat-box.correct .stat-value { color: #4CAF50; }
.stat-box.points .stat-value { color: #FF8C00; }
.stat-box.accuracy .stat-value { color: #2196F3; }

/* 答题界面 */
.quiz-screen {
  position: relative;
  z-index: 1;
}

.progress-bar {
  height: 50px;
  background: linear-gradient(135deg, #F0F0F0, #E8E8E8);
  border-radius: 25px;
  position: relative;
  overflow: hidden;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.progress-fill {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: linear-gradient(90deg, #FF6B6B, #FF8E53, #FFA726);
  border-radius: 25px;
  transition: width 0.5s ease;
}

.progress-text {
  position: relative;
  z-index: 1;
  font-weight: 700;
  color: #555;
  font-size: 15px;
}

.question-card {
  background: white;
  border-radius: 24px;
  padding: 32px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.08);
  border: 2px solid #F0F0F0;
}

.question-type-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 20px;
}

.question-type-badge.phonetic_select {
  background: linear-gradient(135deg, #E3F2FD, #BBDEFB);
  color: #1565C0;
}

.question-type-badge.word_select {
  background: linear-gradient(135deg, #FFF3E0, #FFE0B2);
  color: #E65100;
}

.question-type-badge.pronunciation_match {
  background: linear-gradient(135deg, #F3E5F5, #E1BEE7);
  color: #6A1B9A;
}

.question-body {
  text-align: center;
  margin-bottom: 28px;
}

.word-display {
  font-size: 42px;
  font-weight: 900;
  color: #333;
  margin-bottom: 12px;
}

.phonetic-display {
  font-size: 36px;
  font-weight: 600;
  color: #666;
  font-family: 'Lucida Sans Unicode', sans-serif;
  margin-bottom: 12px;
}

.question-prompt {
  font-size: 17px;
  color: #666;
  margin: 12px 0;
}

.phonetic-hint {
  display: flex;
  justify-content: center;
  gap: 24px;
  font-size: 14px;
  color: #999;
  margin-top: 8px;
}

.play-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #42A5F5, #1E88E5);
  color: white;
  border: none;
  border-radius: 20px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 12px;
  transition: all 0.3s ease;
}

.play-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(33,165,243,0.35);
}

/* 选项 */
.options-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  margin-bottom: 24px;
}

.option-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px 20px;
  border: 2px solid #E8E8E8;
  border-radius: 16px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: left;
  font-size: 17px;
}

.option-btn:hover:not(:disabled) {
  border-color: #FF8E53;
  background: linear-gradient(135deg, #FFFBF5, #FFF5EE);
  transform: translateX(4px);
}

.option-btn.selected {
  border-color: #FF8E53;
  background: linear-gradient(135deg, #FFF0E5, #FFE8DD);
}

.option-btn.correct {
  border-color: #4CAF50 !important;
  background: linear-gradient(135deg, #E8F5E9, #C8E6C9) !important;
}

.option-btn.wrong {
  border-color: #EF5350 !important;
  background: linear-gradient(135deg, #FFEBEE, #FFCDD2) !important;
}

.option-btn:disabled {
  cursor: default;
}

.option-label {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #F5F5F5, #EEE);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #666;
  flex-shrink: 0;
}

.option-text {
  flex: 1;
  font-family: 'Lucida Sans Unicode', monospace;
  font-weight: 500;
}

.option-icon {
  font-size: 20px;
  flex-shrink: 0;
}

/* 答案反馈 */
.answer-feedback {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 20px;
  animation: fadeInUp 0.4s ease;
}

.answer-feedback.correct {
  background: linear-gradient(135deg, #E8F5E9, #C8E6C9);
  border: 2px solid #81C784;
}

.answer-feedback.wrong {
  background: linear-gradient(135deg, #FFEBEE, #FFCDD2);
  border: 2px solid #E57373;
}

.feedback-icon {
  font-size: 40px;
  flex-shrink: 0;
}

.feedback-text strong {
  display: block;
  font-size: 18px;
  margin-bottom: 4px;
}

.feedback-text p {
  margin: 4px 0;
  font-size: 14px;
  color: #666;
}

.points-info {
  font-size: 16px;
  font-weight: 700;
  color: #FF8C00 !important;
}

.action-buttons {
  text-align: center;
}

.submit-btn,
.next-btn {
  padding: 14px 40px;
  font-size: 17px;
  font-weight: 700;
  color: white;
  border: none;
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.submit-btn {
  background: linear-gradient(135deg, #42A5F5, #1E88E5);
  box-shadow: 0 4px 16px rgba(33,165,243,0.3);
}

.submit-btn:hover:not(:disabled) {
  transform: scale(1.03);
  box-shadow: 0 6px 22px rgba(33,165,243,0.4);
}

.submit-btn:disabled {
  background: #CCC;
  cursor: not-allowed;
  box-shadow: none;
}

.next-btn {
  background: linear-gradient(135deg, #66BB6A, #43A047);
  box-shadow: 0 4px 16px rgba(67,160,71,0.3);
}

.next-btn:hover {
  transform: scale(1.03);
  box-shadow: 0 6px 22px rgba(67,160,71,0.4);
}

/* 结果界面 */
.result-screen {
  text-align: center;
  position: relative;
  z-index: 1;
}

.result-title {
  font-size: 36px;
  font-weight: 900;
  color: #333;
  margin-bottom: 28px;
}

.result-card {
  max-width: 480px;
  margin: 0 auto 32px;
  padding: 36px;
  background: white;
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.1);
}

.score-circle {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-bottom: 28px;
  border: 5px solid;
}

.score-circle.excellent {
  background: linear-gradient(135deg, #E8F5E9, #C8E6C9);
  border-color: #4CAF50;
  box-shadow: 0 0 30px rgba(76,175,80,0.3);
}

.score-circle.good {
  background: linear-gradient(135deg, #E3F2FD, #BBDEFB);
  border-color: #2196F3;
  box-shadow: 0 0 30px rgba(33,150,243,0.3);
}

.score-circle.average {
  background: linear-gradient(135deg, #FFF3E0, #FFE0B2);
  border-color: #FF9800;
  box-shadow: 0 0 30px rgba(255,152,0,0.3);
}

.score-circle.need-practice {
  background: linear-gradient(135deg, #FFEBEE, #FFCDD2);
  border-color: #EF5350;
  box-shadow: 0 0 30px rgba(239,83,80,0.3);
}

.score-number {
  font-size: 44px;
  font-weight: 900;
  line-height: 1;
}

.score-total {
  font-size: 20px;
  color: #888;
  font-weight: 600;
}

.result-details {
  margin-bottom: 24px;
}

.result-row {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #F0F0F0;
}

.result-row:last-child {
  border-bottom: none;
}

.result-label {
  color: #666;
  font-size: 15px;
}

.result-value {
  font-weight: 700;
  font-size: 16px;
  color: #333;
}

.result-value.points {
  color: #FF8C00;
}

.result-message {
  font-size: 18px;
  font-weight: 600;
  color: #555;
  padding: 16px;
  background: #F8F9FA;
  border-radius: 12px;
  margin-bottom: 24px;
}

.result-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

.restart-btn,
.view-rewards-btn {
  padding: 14px 32px;
  font-size: 16px;
  font-weight: 700;
  border-radius: 24px;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
}

.restart-btn {
  background: linear-gradient(135deg, #66BB6A, #43A047);
  color: white;
  box-shadow: 0 4px 16px rgba(67,160,71,0.3);
}

.restart-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 22px rgba(67,160,71,0.4);
}

.view-rewards-btn {
  background: linear-gradient(135deg, #FFA726, #FF8E53);
  color: white;
  box-shadow: 0 4px 16px rgba(255,167,38,0.3);
}

.view-rewards-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 22px rgba(255,167,38,0.4);
}

/* 动画 */
.question-fade-enter-active,
.question-fade-leave-active {
  transition: all 0.4s cubic-bezier(0.65, 0, 0.35, 1);
}

.question-fade-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.question-fade-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .challenge-page {
    padding: 20px 16px;
  }

  .page-title {
    font-size: 28px;
  }

  .difficulty-options {
    flex-direction: column;
    align-items: stretch;
  }

  .options-list {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .score-circle {
    width: 120px;
    height: 120px;
  }

  .score-number {
    font-size: 36px;
  }

  .result-actions {
    flex-direction: column;
  }
}
</style>
