<template>
  <div class="comment-page">
    <h2 class="page-title">评论区</h2>
    <div class="row">
      <label>对象类型</label>
      <select v-model="targetType" class="inp">
        <option value="word">word</option>
        <option value="video">video</option>
        <option value="picturebook">picturebook</option>
      </select>
      <label>对象 ID</label>
      <input v-model="targetId" class="inp sm" />
      <button type="button" class="btn" @click="load">刷新</button>
    </div>

    <ul class="list">
      <li v-for="c in comments" :key="c.id" class="item">
        <span class="meta">#{{ c.id }} · 用户 {{ c.userId }}</span>
        <p class="body">{{ c.body }}</p>
        <button
          v-if="canDelete(c)"
          type="button"
          class="del"
          @click="remove(c.id)"
        >
          删除
        </button>
      </li>
    </ul>

    <div v-if="uid" class="compose">
      <textarea v-model="draft" rows="3" class="ta" placeholder="写评论…" maxlength="500" />
      <button type="button" class="btn primary" @click="send">发送</button>
    </div>
    <p v-else class="muted">登录后可发表评论</p>
    <p v-if="error" class="err">{{ error }}</p>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { fetchComments, postComment, deleteComment } from '../api.js'

const targetType = ref('word')
const targetId = ref('apple')
const comments = ref([])
const draft = ref('')
const error = ref('')

const uid = computed(() => {
  try {
    const s = localStorage.getItem('userInfo')
    return s ? JSON.parse(s).id : null
  } catch {
    return null
  }
})

function canDelete(c) {
  return uid.value && c.userId === uid.value
}

async function load() {
  error.value = ''
  try {
    const res = await fetchComments(targetType.value, targetId.value)
    comments.value = res.data || []
  } catch (e) {
    error.value = e.message || '加载失败'
  }
}

async function send() {
  if (!uid.value || !draft.value.trim()) return
  error.value = ''
  try {
    await postComment(uid.value, targetType.value, targetId.value, draft.value.trim())
    draft.value = ''
    await load()
  } catch (e) {
    error.value = e.message || '发送失败（需登录）'
  }
}

async function remove(id) {
  if (!uid.value) return
  try {
    await deleteComment(id, uid.value)
    await load()
  } catch (e) {
    error.value = e.message || '删除失败'
  }
}

onMounted(load)
</script>

<style scoped>
.comment-page {
  max-width: 640px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  color: var(--text-light);
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  margin: 16px 0;
  color: var(--text-muted);
  font-size: 0.85rem;
}
.inp {
  padding: 10px 14px;
  border-radius: 16px;
  border: 1px solid var(--border-color);
  background: var(--input-bg);
  color: var(--text-light);
  transition: all 0.3s ease-in-out;
}
.inp:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(255,127,80,0.15);
}
.inp.sm {
  width: 120px;
}
.btn {
  padding: 8px 16px;
  border-radius: 20px;
  border: 2px solid var(--border-color);
  background: var(--card-bg);
  color: var(--text-light);
  cursor: pointer;
  transition: all 0.3s ease-in-out;
  font-weight: 500;
}
.btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: scale(1.05);
}
.btn.primary {
  background: linear-gradient(135deg, #FF7F50, #FFB65F);
  border: none;
  color: white;
}
.btn.primary:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(255,127,80,0.3);
}
.list {
  list-style: none;
  padding: 0;
  margin: 0 0 20px;
}
.item {
  position: relative;
  padding: 16px;
  margin-bottom: 12px;
  border-radius: 20px;
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  transition: all 0.3s ease-in-out;
}
.item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(255,127,80,0.15);
}
.meta {
  font-size: 0.75rem;
  color: var(--text-muted);
}
.body {
  margin: 8px 0 0;
  color: var(--text-light);
  white-space: pre-wrap;
}
.del {
  position: absolute;
  top: 12px;
  right: 12px;
  font-size: 0.75rem;
  padding: 4px 10px;
  border-radius: 20px;
  border: none;
  background: var(--alert-error-bg);
  color: #E57373;
  cursor: pointer;
  transition: all 0.3s ease-in-out;
}
.del:hover {
  background: #FFB6C1;
  color: white;
  transform: scale(1.05);
}
.compose .ta {
  width: 100%;
  box-sizing: border-box;
  padding: 12px 16px;
  border-radius: 16px;
  border: 1px solid var(--border-color);
  background: var(--input-bg);
  color: var(--text-light);
  margin-bottom: 8px;
  transition: all 0.3s ease-in-out;
}
.compose .ta:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(255,127,80,0.15);
}
.muted,
.err {
  font-size: 0.9rem;
}
.muted {
  color: var(--text-muted);
}
.err {
  color: #E57373;
}
</style>
