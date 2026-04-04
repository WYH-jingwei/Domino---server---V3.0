<template>
  <div class="phonetic-preview">
    <div class="preview-controls">
      <h3>音标排版预览</h3>
      <div class="font-selector">
        <label>音标字体：</label>
        <select v-model="phoneticFont">
          <option value="Doulos SIL">Doulos SIL</option>
          <option value="Charis SIL">Charis SIL</option>
          <option value="Lucida Sans Unicode">Lucida Sans Unicode</option>
        </select>
      </div>
      <div class="size-selector">
        <label>音标大小：</label>
        <input type="range" v-model.number="phoneticSize" min="10" max="24" step="1">
        <span>{{ phoneticSize }}px</span>
      </div>
    </div>

    <div class="preview-content" :style="previewStyles">
      <div
        v-for="(item, index) in phoneticData"
        :key="index"
        class="phonetic-section"
      >
        <div class="superscript-container">
          <span
            v-for="(word, wordIndex) in item.words"
            :key="wordIndex"
            class="word-with-phonetic"
          >
            <span class="phonetic-superscript">{{ word.phonetic }}</span>
            <span class="word-text">{{ word.text }}</span>
          </span>
        </div>
      </div>
    </div>

    <div class="export-buttons">
      <button @click="exportWord" class="export-btn word-btn" :disabled="!text || !phonetic">
        📄 导出Word
      </button>
      <button @click="exportPdf" class="export-btn pdf-btn" :disabled="!text || !phonetic">
        📕 导出PDF
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const props = defineProps({
  text: {
    type: String,
    default: ''
  },
  phonetic: {
    type: String,
    default: ''
  }
})

const phoneticFont = ref('Doulos SIL')
const phoneticSize = ref(14)

const text = computed(() => props.text)
const phonetic = computed(() => props.phonetic)

const phoneticData = computed(() => {
  if (!text.value) return []

  const sentences = text.value.split('. ')
  const phonetics = phonetic.value.split('. ')

  return sentences.map((sentence, index) => ({
    text: sentence + '.',
    phonetic: phonetics[index] || '',
    words: parseWords(sentence, phonetics[index] || '')
  }))
})

const parseWords = (sentence, phonetic) => {
  const words = sentence.split(' ')
  const phonetics = phonetic.split(' ')

  return words.map((word, index) => ({
    text: word,
    phonetic: phonetics[index] || ''
  }))
}

const previewStyles = computed(() => ({
  '--phonetic-font': phoneticFont.value,
  '--phonetic-size': phoneticSize.value + 'px'
}))

const exportWord = async () => {
  if (!text.value || !phonetic.value) {
    ElMessage.warning('请先上传绘本文件生成音标')
    return
  }

  try {
    const response = await request.post('/api/files/picture-book/export/word', {
      text: text.value,
      phonetic: phonetic.value
    }, {
      responseType: 'blob'
    })

    downloadFile(response.data, 'phonetic-book.docx')
    ElMessage.success('Word文档导出成功！')
  } catch (error) {
    console.error('导出Word失败:', error)
    
    if (error.response?.status === 401) {
      ElMessage.error('请先登录后再导出')
    } else if (error.response?.status === 403) {
      ElMessage.error('您没有权限执行此操作，请升级账户')
    } else {
      const errorMsg = error.response?.data?.message || error.message || '导出失败，请重试'
      ElMessage.error(errorMsg)
    }
  }
}

const exportPdf = async () => {
  if (!text.value || !phonetic.value) {
    ElMessage.warning('请先上传绘本文件生成音标')
    return
  }

  try {
    const response = await request.post('/api/files/picture-book/export/pdf', {
      text: text.value,
      phonetic: phonetic.value
    }, {
      responseType: 'blob'
    })

    downloadFile(response.data, 'phonetic-book.pdf')
    ElMessage.success('PDF文档导出成功！')
  } catch (error) {
    console.error('导出PDF失败:', error)
    
    if (error.response?.status === 401) {
      ElMessage.error('请先登录后再导出')
    } else if (error.response?.status === 403) {
      ElMessage.error('您没有权限执行此操作，请升级账户')
    } else {
      const errorMsg = error.response?.data?.message || error.message || '导出失败，请重试'
      ElMessage.error(errorMsg)
    }
  }
}

const downloadFile = (blob, filename) => {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.setAttribute('download', filename)
  document.body.appendChild(link)
  link.click()
  link.remove()
  window.URL.revokeObjectURL(url)
}
</script>

<style scoped>
.phonetic-preview {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  background: #fafafa;
}

.preview-controls {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.preview-controls h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.style-selector,
.font-selector,
.size-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}

.style-selector label,
.font-selector label,
.size-selector label {
  font-size: 14px;
  color: #666;
}

.style-selector select,
.font-selector select {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  background: white;
}

.size-selector input[type="range"] {
  width: 100px;
}

.size-selector span {
  font-size: 14px;
  color: #666;
  min-width: 40px;
}

.preview-content {
  background: white;
  padding: 30px;
  border-radius: 8px;
  min-height: 400px;
  font-family: var(--phonetic-font), 'Calibri', sans-serif;
  max-height: 500px;
  overflow-y: auto;
}

.phonetic-section {
  margin-bottom: 24px;
}

.superscript-container {
  line-height: 2.5;
}

.word-with-phonetic {
  display: inline-block;
  margin-right: 12px;
  position: relative;
}

.phonetic-superscript {
  font-size: calc(var(--phonetic-size) * 0.7);
  color: #999;
  position: absolute;
  top: -14px;
  left: 0;
  white-space: nowrap;
  font-family: var(--phonetic-font), 'Doulos SIL', 'Charis SIL', 'Lucida Sans Unicode', sans-serif;
}

.word-text {
  font-size: 16px;
  color: #000;
}

.export-buttons {
  display: flex;
  gap: 12px;
  margin-top: 20px;
  justify-content: center;
}

.export-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.export-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.export-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.word-btn {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  color: white;
}

.pdf-btn {
  background: linear-gradient(135deg, #F44336 0%, #D32F2F 100%);
  color: white;
}
</style>
