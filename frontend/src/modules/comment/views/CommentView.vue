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
  color: var(--text-light, #e8f4ff);
}
.row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  margin: 16px 0;
  color: var(--text-muted, #8aa4c0);
  font-size: 0.85rem;
}
.inp {
  padding: 8px 10px;
  border-radius: 8px;
  border: 1px solid rgba(0, 180, 255, 0.3);
  background: rgba(10, 25, 41, 0.8);
  color: var(--text-light, #fff);
}
.inp.sm {
  width: 120px;
}
.btn {
  padding: 8px 14px;
  border-radius: 8px;
  border: 1px solid rgba(0, 180, 255, 0.4);
  background: transparent;
  color: var(--text-light, #fff);
  cursor: pointer;
}
.btn.primary {
  background: linear-gradient(90deg, #00b4ff, #7c3aed);
  border: none;
}
.list {
  list-style: none;
  padding: 0;
  margin: 0 0 20px;
}
.item {
  position: relative;
  padding: 12px 12px 12px 12px;
  margin-bottom: 10px;
  border-radius: 10px;
  background: rgba(15, 40, 65, 0.55);
  border: 1px solid rgba(0, 180, 255, 0.15);
}
.meta {
  font-size: 0.75rem;
  color: var(--text-muted, #8aa4c0);
}
.body {
  margin: 8px 0 0;
  color: var(--text-light, #e8f4ff);
  white-space: pre-wrap;
}
.del {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 0.75rem;
  padding: 4px 8px;
  border-radius: 6px;
  border: none;
  background: rgba(248, 113, 113, 0.25);
  color: #fca5a5;
  cursor: pointer;
}
.compose .ta {
  width: 100%;
  box-sizing: border-box;
  padding: 10px;
  border-radius: 8px;
  border: 1px solid rgba(0, 180, 255, 0.3);
  background: rgba(10, 25, 41, 0.8);
  color: var(--text-light, #fff);
  margin-bottom: 8px;
}
.muted,
.err {
  font-size: 0.9rem;
}
.muted {
  color: var(--text-muted, #8aa4c0);
}
.err {
  color: #f87171;
}
</style>
