<!-- src/views/QueryView.vue -->
<template>
  <div class="query-container">
    <h2 class="page-title">英语音标批量查询</h2>

    <!-- 单词输入区域 -->
    <div class="input-section">
      <textarea
          v-model="inputWords"
          placeholder="请输入单词，用空格或换行分隔，或导入文件自动填充"
          rows="10"
          class="word-input"
          @input="updateButtonStatus"
      ></textarea>
    </div>

    <!-- 文件导入区域 -->
    <div class="file-upload-container">
      <h4>文件导入批量查询</h4>
      <input
          type="file"
          id="wordFile"
          accept=".txt,.csv"
          @change="handleFileUpload"
      />
      <label for="wordFile" class="file-upload-label">选择文件</label>
      <div v-if="fileName" class="file-name">
        已选择文件: {{ fileName }}
      </div>
      <p class="file-info">支持格式：TXT(.txt)和CSV(.csv)，最大10MB，最多1000个单词</p>
    </div>

    <!-- 操作按钮 -->
    <div class="button-group">
      <button
          class="btn primary-btn"
          :disabled="!inputWords.trim() || loading"
          @click="searchPhonetic"
      >
        {{ loading ? '查询中...' : '查询音标' }}
      </button>
      <button class="btn info-btn" @click="clearInput">清空</button>
      <button
          class="btn success-btn"
          :disabled="results.length === 0"
          @click="exportResults"
      >
        导出结果
      </button>
    </div>

    <!-- 错误提示 -->
    <div v-if="error" class="error-tip">{{ error }}</div>
    <!-- 新增：收藏成功提示 -->
    <div v-if="successMessage" class="success-tip">{{ successMessage }}</div>

    <!-- 查询结果区域 -->
    <div v-if="results.length > 0" class="results-container">
      <h3>查询结果 <span class="result-count">({{ results.length }})</span></h3>
      <div class="api-info">
        数据来源: DictionaryAPI.dev & 内部词库
      </div>
      <table class="results-table">
        <thead>
        <tr>
          <th>单词</th>
          <th>音标 & 发音</th>
          <th>英文释义</th>
          <th>中文释义</th>
          <th>状态</th>
          <th>操作</th>
          <th>收藏</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="(item, index) in results" :key="index" :class="{ 'not-found': item.hasError }">
          <td class="word-cell">{{ item.word }}</td>
          <td class="phonetic-cell">
            <div v-if="!item.hasError" class="phonetic-group">
              <div v-if="item.usPhonetic" class="phonetic-item">
                <span class="phonetic-label">US:</span>
                <span class="phonetic-text">/{{ item.usPhonetic }}/</span>
                <button 
                  v-if="item.usAudio" 
                  class="play-btn" 
                  @click="playSound(item.usAudio)" 
                  title="播放美式发音"
                  aria-label="播放美式发音"
                >
                  🔊
                </button>
              </div>
              <div v-if="item.ukPhonetic" class="phonetic-item">
                <span class="phonetic-label">UK:</span>
                <span class="phonetic-text">/{{ item.ukPhonetic }}/</span>
                <button 
                  v-if="item.ukAudio" 
                  class="play-btn" 
                  @click="playSound(item.ukAudio)" 
                  title="播放英式发音"
                  aria-label="播放英式发音"
                >
                  🔊
                </button>
              </div>
              <!-- 兼容旧数据：如果都没有特定发音但有通用发音 -->
              <div v-if="!item.usAudio && !item.ukAudio && item.audioUrl" class="phonetic-item">
                <button class="play-btn" @click="playSound(item.audioUrl)" title="播放发音">
                  🔊
                </button>
              </div>
            </div>
            <span v-else class="no-phonetic">无音标</span>
          </td>
          <td class="definition-cell">
            <div v-if="item.enDefinition">{{ item.enDefinition }}</div>
            <span v-else>-</span>
          </td>
          <td class="definition-cell">
            <div v-if="item.zhDefinition" class="zh-text">{{ item.zhDefinition }}</div>
            <span v-else>-</span>
          </td>
          <td class="status-cell">
            <span v-if="!item.hasError" class="status success">✓ 成功</span>
            <span v-else class="status failed">✗ 失败</span>
          </td>
          <td class="action-cell">
            <button
              v-if="item.hasError"
              type="button"
              class="retry-btn"
              :disabled="retryingIndex === index"
              @click="retryRow(index)"
            >
              {{ retryingIndex === index ? '重试中…' : '重试' }}
            </button>
            <span v-else>—</span>
          </td>
          <td class="favorite-cell">
            <button
                v-if="!item.hasError"
                class="favorite-btn"
                @click="toggleFavorite(item)"
                :class="{ 'active': isWordFavorited(item.word) }"
                title="收藏/取消收藏"
            >
              ★
            </button>
            <span v-else class="no-favorite">-</span>
          </td>
        </tr>
        </tbody>
      </table>

      <!-- 统计信息 -->
      <div class="stats">
        <div class="stat-item">
          <span class="stat-label">成功查询:</span>
          <span class="stat-value success">{{ successCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">失败:</span>
          <span class="stat-value failed">{{ failedCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">总单词:</span>
          <span class="stat-value total">{{ results.length }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import request from '@/utils/request';

// 定义后端返回的类型
interface PhoneticResult {
  word: string;
  ukPhonetic?: string;
  usPhonetic?: string;
  audioUrl?: string;
  ukAudio?: string;
  usAudio?: string;
  enDefinition?: string;
  zhDefinition?: string;
  confidenceScore?: number;
  source?: string;
  hasError: boolean;
  errorMessage?: string;
}

// 响应式数据
const inputWords = ref('');
const fileName = ref('');
const loading = ref(false);
const results = ref<PhoneticResult[]>([]);
const error = ref('');
const favorites = ref<string[]>([]);
const successMessage = ref('');
const retryingIndex = ref<number | null>(null);

const router = useRouter();
const route = useRoute();

// 计算属性
const successCount = computed(() => {
  return results.value.filter(item => !item.hasError).length;
});

const failedCount = computed(() => {
  return results.value.filter(item => item.hasError).length;
});

// 页面挂载
onMounted(() => {
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) {
    router.push('/login');
    return;
  }
  loadFavorites();
  
  if (route.query.text) {
    inputWords.value = String(route.query.text);
    searchPhonetic();
  }
});

// 加载收藏列表
const loadFavorites = () => {
  try {
    const saved = localStorage.getItem('favorites');
    if (saved) {
      favorites.value = JSON.parse(saved);
    }
  } catch (e) {
    console.error('加载收藏失败:', e);
    favorites.value = [];
  }
};

// 保存收藏列表
const saveFavorites = () => {
  try {
    localStorage.setItem('favorites', JSON.stringify(favorites.value));
    localStorage.setItem('favoritesLastUpdated', Date.now().toString());
  } catch (e) {
    console.error('保存收藏失败:', e);
  }
};

// 判断是否收藏
const isWordFavorited = (word: string) => {
  return favorites.value.includes(word.toLowerCase());
};

// 切换收藏状态
const toggleFavorite = async (item: PhoneticResult) => {
  const lowerWord = item.word.toLowerCase();
  if (isWordFavorited(lowerWord)) {
    // 取消收藏
    favorites.value = favorites.value.filter(w => w !== lowerWord);
    showSuccessMessage(`已取消收藏 ${item.word}`);
    // 这里可选：调用后端删除收藏接口
    try {
      const userInfoStr = localStorage.getItem('userInfo');
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr);
        await request.delete('/queries/favorite', {
           params: { userId: userInfo.id, word: lowerWord }
        });
      }
    } catch (e) {
      console.error('取消后端收藏失败', e);
    }
  } else {
    // 添加收藏
    favorites.value.push(lowerWord);
    showSuccessMessage(`已收藏 ${item.word}`);
    
    // 保存到后端数据库
    try {
      const userInfoStr = localStorage.getItem('userInfo');
      if (userInfoStr) {
        const userInfo = JSON.parse(userInfoStr);
        if (userInfo.id) {
          // 构造包含双语释义的JSON数据
          const phoneticData = JSON.stringify({
            ukPhonetic: item.ukPhonetic,
            usPhonetic: item.usPhonetic,
            audioUrl: item.audioUrl,
            ukAudio: item.ukAudio,
            usAudio: item.usAudio,
            enDefinition: item.enDefinition,
            zhDefinition: item.zhDefinition
          });
          
          await request.post('/queries/favorite', {
            word: lowerWord,
            phoneticData: phoneticData
          }, {
            params: { userId: userInfo.id }
          });
        }
      }
    } catch (err: any) {
      console.error('保存收藏到后端失败:', err);
      if (err.response?.data?.message?.includes('FOREIGN KEY') || err.response?.data?.message?.includes('外键')) {
        localStorage.removeItem('userInfo');
        localStorage.removeItem('token');
        router.push('/login');
      }
    }
  }
  saveFavorites();
};

const showSuccessMessage = (message: string) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = '';
  }, 3000);
};

const updateButtonStatus = () => {
  error.value = '';
};

const handleFileUpload = (event: Event) => {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;

  const validExtensions = ['.txt', '.csv'];
  const extension = file.name.substring(file.name.lastIndexOf('.')).toLowerCase();
  if (!validExtensions.includes(extension)) {
    error.value = '请上传TXT(.txt)或CSV(.csv)格式的文件';
    target.value = '';
    return;
  }

  if (file.size > 10 * 1024 * 1024) {
    error.value = '文件大小不能超过10MB';
    target.value = '';
    return;
  }

  fileName.value = file.name;
  loading.value = true;
  error.value = '';

  const reader = new FileReader();
  reader.onload = (e) => {
    try {
      let content = e.target?.result as string;
      content = content.replace(/[\x00-\x08\x0B\x0C\x0E-\x1F\x7F-\x9F]/g, '');
      inputWords.value = content;
      
      const words = inputWords.value.trim().split(/[\s\n,]+/).filter(word => word.length > 0);
      const uniqueWords = [...new Set(words.map(word => word.toLowerCase()))];
      
      if (uniqueWords.length === 0) {
        error.value = '文件中未找到有效单词';
        loading.value = false;
        return;
      }
      
      adjustTextareaHeight();
      updateButtonStatus();
      successMessage.value = `文件解析成功，共 ${uniqueWords.length} 个单词`;
    } catch (err: any) {
      console.error('文件解析失败:', err);
      error.value = `文件解析失败: ${err.message || '请检查文件格式'}`;
      fileName.value = '';
      target.value = '';
    } finally {
      loading.value = false;
    }
  };
  reader.onerror = () => {
    error.value = '文件读取失败，请重新选择';
    fileName.value = '';
    target.value = '';
    loading.value = false;
  };
  reader.readAsText(file);
};

const adjustTextareaHeight = () => {
  const textarea = document.querySelector('.word-input') as HTMLElement;
  if (textarea) {
    textarea.style.height = 'auto';
    textarea.style.height = `${textarea.scrollHeight + 10}px`;
  }
};

const retryRow = async (index: number) => {
  const row = results.value[index];
  if (!row?.word) return;
  const userInfoStr = localStorage.getItem('userInfo');
  if (!userInfoStr) {
    router.push('/login');
    return;
  }
  const userInfo = JSON.parse(userInfoStr);
  retryingIndex.value = index;
  error.value = '';
  try {
    const response = await request.post(
      '/queries',
      { text: row.word },
      { params: { userId: userInfo.id } }
    );
    if (response.success && Array.isArray(response.data) && response.data.length > 0) {
      results.value[index] = response.data[0] as PhoneticResult;
      successMessage.value = `已重试「${row.word}」`;
    } else {
      error.value = response.message || '重试失败';
    }
  } catch (err: any) {
    error.value = err.response?.data?.message || err.message || '重试失败';
  } finally {
    retryingIndex.value = null;
  }
};

// 调用后端API查询音标
const searchPhonetic = async () => {
  loading.value = true;
  error.value = '';
  results.value = [];

  try {
    const userInfoStr = localStorage.getItem('userInfo');
    if (!userInfoStr) {
        router.push('/login');
        return;
    }
    const userInfo = JSON.parse(userInfoStr);

    const response = await request.post('/queries', {
        text: inputWords.value.trim()
    }, {
        params: { userId: userInfo.id }
    });

    if (response.success) {
        results.value = response.data;
        const successCount = results.value.filter(item => !item.hasError).length;
        const failedCount = results.value.filter(item => item.hasError).length;
        successMessage.value = `查询完成：成功 ${successCount} 个，失败 ${failedCount} 个`;
    } else {
        error.value = response.message || '查询失败';
    }

  } catch (err: any) {
    console.error('音标查询错误:', err);
    const errorMsg = err.response?.data?.message || err.message || '';
    if (errorMsg.includes('Referential integrity') || errorMsg.includes('FOREIGN KEY') || errorMsg.includes('constraint violation')) {
      // 用户ID无效（可能是数据库重置导致的），强制登出
      localStorage.removeItem('userInfo');
      localStorage.removeItem('token');
      router.push('/login');
      return;
    }
    error.value = `查询失败：${errorMsg || '请检查网络连接或稍后重试'}`;
  } finally {
    loading.value = false;
  }
};

// 播放发音
const playSound = (audioUrl: string) => {
  if (audioUrl) {
    const audio = new Audio(audioUrl);
    audio.play().catch(e => console.error("播放音频失败", e));
  }
};

// TTS 朗读
const speakText = (text: string, type: 'US' | 'UK') => {
  if (!window.speechSynthesis) {
    console.warn('浏览器不支持语音合成');
    return;
  }
  
  const utterance = new SpeechSynthesisUtterance(text);
  // 尝试设置口音
  if (type === 'UK') {
    utterance.lang = 'en-GB';
  } else {
    utterance.lang = 'en-US';
  }
  
  window.speechSynthesis.speak(utterance);
};

// 清空输入
const clearInput = () => {
  inputWords.value = '';
  fileName.value = '';
  results.value = [];
  error.value = '';
  const fileInput = document.getElementById('wordFile') as HTMLInputElement;
  if (fileInput) fileInput.value = '';
  updateButtonStatus();
};

// 导出结果
const exportResults = () => {
  try {
    const exportData = results.value.map(item => ({
      单词: item.word,
      美式音标: item.usPhonetic || '',
      英式音标: item.ukPhonetic || '',
      英文释义: item.enDefinition || '',
      中文释义: item.zhDefinition || '',
      状态: !item.hasError ? '成功' : '失败'
    }));

    const headers = ['单词', '美式音标', '英式音标', '英文释义', '中文释义', '状态'];
    const csvRows = [
      headers.join(','),
      ...exportData.map(row =>
          headers.map(header =>
              `"${String(row[header as keyof typeof row] || '').replace(/"/g, '""')}"`
          ).join(',')
      )
    ];

    const csvString = csvRows.join('\n');
    const blob = new Blob(['\ufeff' + csvString], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `双语查询结果_${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    URL.revokeObjectURL(url);

    error.value = '';
    setTimeout(() => {
      alert('导出成功！已下载CSV文件。');
    }, 100);
  } catch (err: any) {
    error.value = '导出失败，请重试';
    console.error('导出错误:', err);
  }
};
</script>

<style scoped>
.query-container {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 30px;
  backdrop-filter: blur(10px);
  border: 1px solid var(--border-color);
}

.page-title {
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 20px;
  font-size: 24px;
}

.input-section {
  margin-bottom: 20px;
}

.word-input {
  width: 100%;
  padding: 12px;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  background: var(--input-bg);
  color: var(--text-light);
  font-size: 16px;
  resize: vertical;
  min-height: 200px;
  font-family: 'Courier New', monospace;
}

.file-upload-container {
  margin-bottom: 20px;
  padding: 15px;
  background: var(--card-bg);
  border-radius: 8px;
}

.file-upload-label {
  cursor: pointer;
  padding: 8px 16px;
  background: var(--primary-color);
  color: var(--text-light);
  border-radius: 4px;
  display: inline-block;
  margin: 10px 0;
  transition: background 0.3s ease;
}

.file-upload-label:hover {
  background: var(--primary-hover);
}

.file-name {
  font-size: 14px;
  color: var(--text-light);
  margin: 10px 0;
  padding: 5px 10px;
  background: var(--primary-light);
  border-radius: 4px;
  display: inline-block;
}

.file-info {
  font-size: 12px;
  color: var(--text-muted);
}

.error-tip {
  color: var(--danger-color);
  font-size: 14px;
  padding: 8px;
  background: var(--alert-error-bg);
  border-radius: 8px;
  margin-bottom: 10px;
  text-align: center;
}

.success-tip {
  color: var(--accent-color);
  font-size: 14px;
  padding: 8px;
  background: var(--alert-success-bg);
  border-radius: 8px;
  margin-bottom: 10px;
  text-align: center;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
  min-width: 120px;
}

.primary-btn {
  background: var(--primary-color);
  color: var(--text-light);
}

.primary-btn:hover {
  background: var(--primary-hover);
  transform: translateY(-2px);
}

.primary-btn:disabled {
  background: var(--disabled-bg);
  cursor: not-allowed;
  transform: none;
}

.info-btn {
  background: var(--info-color);
  color: var(--text-light);
}

.info-btn:hover {
  background: var(--info-hover);
  transform: translateY(-2px);
}

.success-btn {
  background: var(--secondary-color);
  color: var(--text-light);
}

.success-btn:hover {
  background: var(--secondary-hover);
  transform: translateY(-2px);
}

.success-btn:disabled {
  background: var(--disabled-bg);
  cursor: not-allowed;
  transform: none;
}

.results-container {
  margin-top: 30px;
}

.api-info {
  font-size: 12px;
  color: var(--text-muted);
  text-align: right;
  margin-bottom: 15px;
}

.result-count {
  font-size: 14px;
  color: var(--text-muted);
  font-weight: normal;
}

.results-table {
  width: 100%;
  border-collapse: collapse;
  background: var(--card-bg);
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 20px;
}

.results-table th, .results-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.results-table th {
  background: var(--primary-light);
  font-weight: 600;
  color: var(--text-light);
}

.results-table tr:hover {
  background: var(--hover-bg);
}

.results-table tr.not-found {
  background: var(--alert-error-bg);
}

.word-cell {
  font-weight: 600;
  color: var(--text-light);
}

.phonetic-cell {
  font-family: 'Courier New', monospace;
  color: var(--primary-color);
  font-size: 14px;
}

.phonetic-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.phonetic-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.phonetic-label {
  font-size: 12px;
  color: var(--text-muted);
  font-weight: bold;
}

.play-btn {
  background: none;
  border: none;
  color: var(--secondary-color);
  cursor: pointer;
  font-size: 14px;
  padding: 2px 6px;
}

.play-btn:hover {
  transform: scale(1.1);
}

.no-phonetic {
  color: var(--text-muted);
  font-style: italic;
}

.definition-cell {
  max-width: 250px;
  font-size: 14px;
  line-height: 1.4;
  color: var(--text-muted);
}

.zh-text {
  color: var(--text-light);
}

.status-cell .status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
  font-weight: 500;
}

.status.success {
  background: var(--alert-success-bg);
  color: var(--accent-color);
}

.status.failed {
  background: var(--alert-error-bg);
  color: var(--danger-color);
}

.action-cell {
  text-align: center;
  white-space: nowrap;
}

.retry-btn {
  font-size: 12px;
  padding: 4px 10px;
  cursor: pointer;
  border-radius: 6px;
  border: 1px solid var(--primary-color);
  background: transparent;
  color: var(--primary-color);
}

.retry-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.favorite-cell {
  text-align: center;
}

.favorite-btn {
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  font-size: 20px;
  transition: all 0.2s ease;
}

.favorite-btn.active {
  color: var(--accent-color);
}

.favorite-btn:hover {
  transform: scale(1.2);
}

.stats {
  display: flex;
  gap: 20px;
  justify-content: center;
  margin-top: 20px;
  padding: 15px;
  background: var(--card-bg);
  border-radius: 8px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
}

.stat-value.success {
  color: var(--accent-color);
}

.stat-value.failed {
  color: var(--danger-color);
}

.stat-value.total {
  color: var(--primary-color);
}

@media (max-width: 768px) {
  .query-container {
    padding: 20px;
  }

  .results-table {
    display: block;
    overflow-x: auto;
  }

  .button-group {
    flex-direction: column;
  }

  .btn {
    width: 100%;
  }
}
</style>
