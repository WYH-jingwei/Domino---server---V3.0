<template>
  <div class="picture-book-page">
    <div class="page-header">
      <h1>绘本音标标注与动画生成</h1>
      <p>上传绘本文件，自动生成音标标注，并支持导出为Word/PDF文档</p>
    </div>

    <div class="upload-section">
      <el-card class="upload-card">
        <template #header>
          <div class="card-header">
            <span>上传绘本文件</span>
          </div>
        </template>

        <el-upload
          ref="uploadRef"
          class="upload-demo"
          drag
          action="/api/files/picture-book/upload"
          :auto-upload="false"
          :on-change="handleFileChange"
          :limit="1"
          accept=".docx,.pdf"
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            拖拽文件到此处或 <em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              仅支持.docx和.pdf格式的文件，文件大小不超过10MB
            </div>
          </template>
        </el-upload>

        <div class="upload-actions">
          <el-button type="primary" @click="uploadFile" :loading="uploading" :disabled="uploading">
            {{ uploading ? '处理中...' : '开始处理' }}
          </el-button>
          <el-button @click="resetUpload" :disabled="uploading">重置</el-button>
        </div>

        <div v-if="uploading" class="progress-section">
          <el-progress 
            :percentage="uploadProgress" 
            :status="uploadStatus"
            :stroke-width="20"
            :text-inside="true"
          />
          <div class="progress-info">
            <span>{{ progressMessage }}</span>
            <span class="time-remaining" v-if="estimatedTime > 0">
              预计剩余时间: {{ formatTime(estimatedTime) }}
            </span>
          </div>
        </div>
      </el-card>
    </div>

    <div v-if="text && phonetic" class="content-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="preview-card">
            <template #header>
              <div class="card-header">
                <span>音标排版预览</span>
              </div>
            </template>
            <PhoneticPreview :text="text" :phonetic="phonetic" />
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card class="preview-card">
            <template #header>
              <div class="card-header">
                <span>动画预览</span>
              </div>
            </template>
            <AnimationPreview
              :animation-data="animationData"
              :animation-type="animationType"
              :character-image="characterImage"
            />
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import request from '../utils/request'
import PhoneticPreview from '../components/PhoneticPreview.vue'
import AnimationPreview from '../components/AnimationPreview.vue'

const uploadRef = ref(null)
const uploading = ref(false)
const text = ref('')
const phonetic = ref('')
const pageImages = ref([])
const animationData = ref(null)
const animationType = ref('lottie')
const characterImage = ref('/images/character.png')
const selectedFile = ref(null)
const uploadProgress = ref(0)
const uploadStatus = ref('')
const progressMessage = ref('准备上传...')
const estimatedTime = ref(0)
const startTime = ref(0)
const processedWords = ref(0)
const totalWords = ref(0)

const handleFileChange = (file, fileList) => {
  console.log('文件选择:', file)
  console.log('文件列表:', fileList)
  selectedFile.value = file
}

const uploadFile = async () => {
  const file = selectedFile.value
  if (!file) {
    ElMessage.warning('请先选择文件')
    return
  }

  uploading.value = true
  uploadProgress.value = 0
  uploadStatus.value = ''
  progressMessage.value = '正在上传文件...'
  estimatedTime.value = 0
  startTime.value = Date.now()
  processedWords.value = 0
  totalWords.value = 0

  const formData = new FormData()
  formData.append('file', file.raw)

  try {
    progressMessage.value = '正在上传文件...'
    uploadProgress.value = 10

    const response = await request.post('/api/files/picture-book/upload', formData)

    if (response.success) {
      uploadProgress.value = 100
      uploadStatus.value = 'success'
      progressMessage.value = '处理完成！'
      estimatedTime.value = 0

      text.value = response.text
      phonetic.value = response.phonetic
      pageImages.value = response.images || []

      ElMessage.success('绘本处理成功！')

      if (pageImages.value.length > 0) {
        animationData.value = {
          text: text.value,
          pageTexts: response.pageTexts || [],
          images: pageImages.value
        }
        animationType.value = 'scene'
      } else {
        animationData.value = createSampleAnimation()
        animationType.value = 'lottie'
      }
    } else {
      uploadStatus.value = 'exception'
      progressMessage.value = response.message || '处理失败'
      ElMessage.error(response.message || '处理失败')
    }
  } catch (error) {
    console.error('上传失败:', error)
    uploadStatus.value = 'exception'
    progressMessage.value = '上传失败，请重试'
    ElMessage.error('上传失败，请重试')
  } finally {
    uploading.value = false
  }
}

const resetUpload = () => {
  uploadRef.value?.clearFiles()
  selectedFile.value = null
  text.value = ''
  phonetic.value = ''
  pageImages.value = []
  animationData.value = null
  uploadProgress.value = 0
  uploadStatus.value = ''
  progressMessage.value = ''
  estimatedTime.value = 0
}

const formatTime = (seconds) => {
  if (seconds < 60) {
    return `${Math.round(seconds)}秒`
  } else if (seconds < 3600) {
    const minutes = Math.floor(seconds / 60)
    const secs = Math.round(seconds % 60)
    return `${minutes}分${secs}秒`
  } else {
    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    return `${hours}小时${minutes}分`
  }
}

const createSampleAnimation = () => {
  if (!text.value) {
    return createDefaultAnimation()
  }

  let lines = []
  if (text.value) {
    lines = text.value.split(/[.!?。！？]/).filter(line => line.trim().length > 0)
  }
  
  if (lines.length === 0) {
    lines = ["暂无故事内容", "请先提取文本或手动输入"]
  }

  const durationPerLine = 60
  const totalFrames = Math.max(lines.length * durationPerLine, 120)
  
  const layers = lines.map((line, index) => {
    const startFrame = index * durationPerLine
    const endFrame = (index + 1) * durationPerLine

    const colorSeed = (index + 1) * 0.17
    const color = [Math.abs(Math.sin(colorSeed)), Math.abs(Math.sin(colorSeed + 1)), Math.abs(Math.sin(colorSeed + 2)), 1]
    const size = 60 + ((index * 13) % 50)
    const x1 = 128 + ((index * 37) % 256)
    const y1 = 128 + ((index * 61) % 256)
    const x2 = 384 - ((index * 53) % 256)
    const y2 = 384 - ((index * 29) % 256)

    return {
      ddd: 0,
      ind: index + 1,
      ty: 4,
      nm: `Story Element ${index + 1}`,
      sr: 1,
      ks: {
        o: { a: 0, k: 100, ix: 11 },
        r: { a: 0, k: 0, ix: 10 },
        p: {
          a: 1,
          k: [
            {
              t: startFrame,
              s: [x1, y1, 0],
              e: [x2, y2, 0],
              i: { x: [0.667], y: [1] },
              o: { x: [0.333], y: [0] }
            },
            { t: endFrame }
          ],
          ix: 2
        },
        a: { a: 0, k: [0, 0, 0], ix: 1 },
        s: { a: 0, k: [100, 100, 100], ix: 6 }
      },
      ao: 0,
      shapes: [
        {
          ty: 'gr',
          it: [
            {
              d: 1,
              ty: 'el',
              s: { a: 0, k: [size, size], ix: 2 },
              p: { a: 0, k: [0, 0], ix: 3 },
              nm: 'Ellipse Path 1',
              mn: 'ADBE Vector Shape - Ellipse',
              hd: false
            },
            {
              ty: 'fl',
              c: { a: 0, k: color, ix: 4 },
              o: { a: 0, k: 100, ix: 5 },
              r: 1,
              bm: 0,
              nm: 'Fill 1',
              mn: 'ADBE Vector Graphic - Fill',
              hd: false
            },
            {
              ty: 'tr',
              p: { a: 0, k: [0, 0], ix: 2 },
              a: { a: 0, k: [0, 0], ix: 1 },
              s: { a: 0, k: [100, 100], ix: 3 },
              r: { a: 0, k: 0, ix: 6 },
              o: { a: 0, k: 100, ix: 7 },
              sk: { a: 0, k: 0, ix: 4 },
              sa: { a: 0, k: 0, ix: 5 },
              nm: 'Transform'
            }
          ],
          nm: 'Ellipse 1',
          np: 3,
          cix: 2,
          bm: 0,
          ix: 1,
          mn: 'ADBE Vector Group',
          hd: false
        }
      ],
      ip: startFrame,
      op: endFrame,
      st: startFrame,
      bm: 0
    }
  })

  // 添加背景层
  layers.push({
    ddd: 0,
    ind: layers.length + 1,
    ty: 1, // Solid Layer
    nm: 'Background',
    sr: 1,
    ks: {
      o: { a: 0, k: 100, ix: 11 },
      r: { a: 0, k: 0, ix: 10 },
      p: { a: 0, k: [256, 256, 0], ix: 2 },
      a: { a: 0, k: [256, 256, 0], ix: 1 },
      s: { a: 0, k: [100, 100, 100], ix: 6 }
    },
    ao: 0,
    sw: 512,
    sh: 512,
    sc: '#f0f2f5', // 浅灰背景
    ip: 0,
    op: totalFrames,
    st: 0,
    bm: 0
  })

  return {
    v: '5.7.0',
    fr: 30,
    ip: 0,
    op: totalFrames,
    w: 512,
    h: 512,
    nm: 'Story Animation',
    ddd: 0,
    assets: [],
    layers: layers
  }
}

const createDefaultAnimation = () => {
  return {
    v: '5.7.0',
    fr: 60,
    ip: 0,
    op: 120,
    w: 512,
    h: 512,
    nm: 'Sample Animation',
    ddd: 0,
    assets: [],
    layers: [
      {
        ddd: 0,
        ind: 1,
        ty: 4,
        nm: 'Shape Layer 1',
        sr: 1,
        ks: {
          o: { a: 0, k: 100, ix: 11 },
          r: { a: 0, k: 0, ix: 10 },
          p: { a: 0, k: [256, 256, 0], ix: 2 },
          a: { a: 0, k: [0, 0, 0], ix: 1 },
          s: { a: 0, k: [100, 100, 100], ix: 6 }
        },
        ao: 0,
        shapes: [
          {
            ty: 'gr',
            it: [
              {
                d: 1,
                ty: 'el',
                s: { a: 0, k: [100, 100], ix: 2 },
                p: { a: 0, k: [0, 0], ix: 3 },
                nm: 'Ellipse Path 1',
                mn: 'ADBE Vector Shape - Ellipse',
                hd: false
              },
              {
                ty: 'fl',
                c: { a: 0, k: [0.4, 0.49, 0.92, 1], ix: 4 },
                o: { a: 0, k: 100, ix: 5 },
                r: 1,
                bm: 0,
                nm: 'Fill 1',
                mn: 'ADBE Vector Graphic - Fill',
                hd: false
              },
              {
                ty: 'tr',
                p: { a: 0, k: [0, 0], ix: 2 },
                a: { a: 0, k: [0, 0], ix: 1 },
                s: { a: 0, k: [100, 100], ix: 3 },
                r: { a: 0, k: 0, ix: 6 },
                o: { a: 0, k: 100, ix: 7 },
                sk: { a: 0, k: 0, ix: 4 },
                sa: { a: 0, k: 0, ix: 5 },
                nm: 'Transform'
              }
            ],
            nm: 'Ellipse 1',
            np: 3,
            cix: 2,
            bm: 0,
            ix: 1,
            mn: 'ADBE Vector Group',
            hd: false
          }
        ],
        ip: 0,
        op: 120,
        st: 0,
        bm: 0
      }
    ]
  }
}
</script>

<style scoped>
.picture-book-page {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: var(--text-light);
  margin-bottom: 10px;
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-header p {
  font-size: 14px;
  color: var(--text-muted);
}

.upload-section {
  margin-bottom: 30px;
}

.upload-card {
  border-radius: 20px;
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.upload-demo {
  margin-bottom: 20px;
}

.el-icon--upload {
  font-size: 67px;
  color: var(--primary-color);
  margin-bottom: 16px;
}

.el-upload__text {
  font-size: 14px;
  color: var(--text-light);
}

.el-upload__text em {
  color: var(--primary-color);
  font-style: normal;
}

.el-upload__tip {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 7px;
}

.upload-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

.progress-section {
  margin-top: 20px;
  padding: 16px;
  background-color: #FFF8F0;
  border-radius: 20px;
  border: 1px solid var(--border-color);
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  font-size: 14px;
  color: var(--text-light);
}

.time-remaining {
  color: var(--primary-color);
  font-weight: 500;
}

.content-section {
  margin-top: 30px;
}

.preview-card {
  border-radius: 20px;
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  height: 100%;
}
</style>
