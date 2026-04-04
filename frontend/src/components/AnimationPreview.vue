<template>
  <div class="animation-preview">
    <div class="preview-header">
      <h3>AI 视频生成</h3>
    </div>

    <div class="preview-content">
      <!-- 视频播放区域 -->
      <div class="video-stage">
        <video 
          v-if="videoUrl" 
          :src="videoUrl" 
          controls 
          autoplay 
          loop 
          class="video-player"
        ></video>
        <div v-else class="placeholder">
          <div v-if="status === 'GENERATING'" class="loading-state">
            <div class="spinner"></div>
            <p>AI 正在绘制梦境... {{ progress }}%</p>
          </div>
          <div v-else class="empty-state">
            <span class="icon">🎬</span>
            <p>点击下方按钮开始生成视频</p>
          </div>
        </div>
      </div>

      <!-- 控制区域 -->
      <div class="controls-section">
        <div class="input-group">
          <label>提示词 (Prompt)</label>
          <textarea 
            v-model="prompt" 
            placeholder="描述你想生成的画面，例如：小女孩在森林里奔跑，阳光透过树叶..."
            rows="3"
            :disabled="status === 'GENERATING'"
          ></textarea>
        </div>

        <div class="settings-row">
          <div class="setting-item">
            <label>AI 模型</label>
            <select v-model="provider" :disabled="status === 'GENERATING'">
              <option value="MOCK">Mock (快速测试)</option>
              <option value="FAL_AI">Stable Video Diffusion (Fal.ai)</option>
              <option value="RUNWAY" disabled>Runway Gen-3 (即将上线)</option>
            </select>
          </div>
          
          <div class="setting-item">
            <label>时长</label>
            <select v-model="seconds" :disabled="status === 'GENERATING'">
              <option :value="3">3秒</option>
              <option :value="5">5秒</option>
              <option :value="10">10秒</option>
            </select>
          </div>
        </div>

        <div class="action-bar">
          <button 
            class="generate-btn" 
            @click="generateVideo" 
            :disabled="status === 'GENERATING' || !canGenerate"
          >
            {{ status === 'GENERATING' ? '生成中...' : '✨ 开始生成视频' }}
          </button>
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onUnmounted, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import WebSocketService from '../utils/websocket'

const props = defineProps({
  animationData: {
    type: [String, Object],
    default: null
  }
})

// 状态
const prompt = ref('')
const provider = ref('MOCK')
const seconds = ref(5)
const status = ref('IDLE') // IDLE, GENERATING, SUCCEEDED, FAILED
const progress = ref(0)
const videoUrl = ref('')
const errorMessage = ref('')
// let pollTimer = null - 已废弃，改用 WebSocket

// 计算属性
const canGenerate = computed(() => {
  return prompt.value.trim().length > 0
})

// 监听数据变化，自动填充提示词
watch(() => props.animationData, (newData) => {
  if (newData) {
    let text = ''
    if (typeof newData === 'string') {
      try {
        const obj = JSON.parse(newData)
        text = obj.text || ''
      } catch (e) {
        text = newData
      }
    } else if (typeof newData === 'object') {
      text = newData.text || (Array.isArray(newData.pageTexts) ? newData.pageTexts.join(' ') : '')
    }
    
    // 如果提示词为空，才自动填充
    if (!prompt.value && text) {
      prompt.value = text.slice(0, 200) // 限制长度
    }
  }
}, { immediate: true })

// 方法
const connectWebSocket = () => {
  WebSocketService.connect(
    () => console.log('WebSocket Connected'),
    (err) => console.error('WebSocket Error:', err)
  )
}

const generateVideo = async () => {
  if (!prompt.value) return
  
  status.value = 'GENERATING'
  progress.value = 0
  errorMessage.value = ''
  videoUrl.value = ''

  if (!WebSocketService.connected) {
    connectWebSocket()
  }

  try {
    // 1. 准备图片数据 (如果 animationData 里有图片)
    const shots = []
    let images = []
    if (props.animationData && typeof props.animationData === 'object' && Array.isArray(props.animationData.images)) {
      images = props.animationData.images
    }

    // 简单策略：如果有图，就用第一张图；如果没有，就纯文生视频（虽然目前后端可能需要图，但Mock模式不校验）
    if (images.length > 0) {
      const firstImg = images[0]
      const imgUrl = typeof firstImg === 'string' ? firstImg : (firstImg.dataUrl || '')
      
      shots.push({
        imageDataUrl: imgUrl,
        pageText: prompt.value,
        seconds: seconds.value
      })
    } else {
      // 构造一个假的 shot，或者后端需要放宽校验
      // 这里假设用户至少上传了绘本，所以 images 不会为空
      // 如果真的为空，我们为了演示，可以传一个空的 shot 看看后端反应，或者提示用户
      if (!props.animationData) {
        throw new Error('请先加载绘本内容')
      }
    }

    const payload = {
      provider: provider.value,
      seconds: seconds.value,
      style: 'cinematic', // 默认风格
      shots: shots
    }

    // 2. 提交任务
    const res = await request.post('/api/video/jobs', payload)
    const jobId = res.jobId

    // 3. 订阅进度 (替代轮询)
    WebSocketService.subscribe(`/topic/jobs/${jobId}`, async (msg) => {
      console.log('Progress update:', msg)
      handleProgressMessage(msg, jobId)
    })

    // 4. 立即检查一次状态，防止订阅前任务已完成或错过消息
    const initialStatus = await request.get(`/api/video/jobs/${jobId}`)
    if (initialStatus.status === 'SUCCEEDED' || initialStatus.status === 'FAILED' || initialStatus.status === 'CANCELLED' || initialStatus.status === 'CANCELED') {
      handleProgressMessage(initialStatus, jobId)
    }

  } catch (e) {
    handleError(e)
  }
}

const handleProgressMessage = async (msg, jobId) => {
  if (msg.status) {
    if (msg.status === 'PENDING' || msg.status === 'RUNNING') {
      status.value = 'GENERATING'
      progress.value = msg.progress || 0
    } else if (msg.status === 'SUCCEEDED') {
      // 避免重复处理
      if (status.value === 'SUCCEEDED') return
      
      status.value = 'SUCCEEDED'
      progress.value = 100
      WebSocketService.unsubscribe(`/topic/jobs/${jobId}`)
      
      try {
        // 如果 msg 里没有 results (WebSocket 消息通常没有)，需要重新获取
        let results = msg.results
        if (!results) {
           const jobRes = await request.get(`/api/video/jobs/${jobId}`)
           results = jobRes.results
        }
        
        if (results && results.length > 0) {
          const resultPath = results[0].downloadUrl
          videoUrl.value = resultPath.startsWith('http') ? resultPath : `/api${resultPath.replace('/api', '')}`
          // 修正：如果 downloadUrl 已经是 /api 开头，不需要再加 /api，取决于后端返回
          // 这里假设后端返回 /jobs/xxx/result，需确认
          // 如果后端返回的是相对路径，且我们有 proxy，直接用即可
          videoUrl.value = resultPath
        }
        ElMessage.success('视频生成成功！')
      } catch (err) {
        console.error('Failed to fetch result url', err)
        errorMessage.value = '获取视频结果失败'
      }
    } else if (msg.status === 'FAILED' || msg.status === 'CANCELLED' || msg.status === 'CANCELED') {
      status.value = 'FAILED'
      errorMessage.value = msg.message || msg.errorMessage || '生成失败'
      WebSocketService.unsubscribe(`/topic/jobs/${jobId}`)
    }
  }
}

const handleError = (e) => {
  status.value = 'FAILED'
  errorMessage.value = e.message || '未知错误'
  ElMessage.error(errorMessage.value)
}

onMounted(() => {
  connectWebSocket()
})

onUnmounted(() => {
  WebSocketService.disconnect()
})
</script>

<style scoped>
.animation-preview {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
}

.preview-header h3 {
  margin: 0 0 20px 0;
  color: #2c3e50;
  font-size: 20px;
  font-weight: 600;
}

.video-stage {
  width: 100%;
  aspect-ratio: 16/9;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 24px;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}

.video-player {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.placeholder {
  color: #fff;
  text-align: center;
}

.empty-state .icon {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
  opacity: 0.8;
}

.loading-state .spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(255,255,255,0.3);
  border-radius: 50%;
  border-top-color: #fff;
  animation: spin 1s ease-in-out infinite;
  margin: 0 auto 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.controls-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.input-group label,
.setting-item label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #4a5568;
}

textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  resize: vertical;
  font-family: inherit;
  transition: border-color 0.2s;
}

textarea:focus {
  outline: none;
  border-color: #667eea;
}

.settings-row {
  display: flex;
  gap: 20px;
}

.setting-item {
  flex: 1;
}

select {
  width: 100%;
  padding: 10px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
}

.generate-btn {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.generate-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.generate-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  background: #a0aec0;
}

.error-message {
  color: #e53e3e;
  font-size: 14px;
  text-align: center;
}
</style>
