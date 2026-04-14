<!-- src/views/AdminView.vue -->
<template>
  <div class="admin-container">
    <h2 class="page-title">管理员控制台</h2>

    <!-- 统计信息卡片 -->
    <div class="stats-section">
      <div class="stat-card">
        <div class="stat-title">总用户数</div>
        <div class="stat-value">{{ systemStats.totalUsers || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">活跃用户</div>
        <div class="stat-value">{{ systemStats.activeUsers || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">总查询数</div>
        <div class="stat-value">{{ systemStats.totalQueries || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">收藏总数</div>
        <div class="stat-value">{{ systemStats.totalFavorites || 0 }}</div>
      </div>
    </div>

    <!-- 用户管理表格 -->
    <div class="users-section">
      <div class="section-header">
        <h3>用户管理</h3>
      </div>
      <div class="table-container">
        <table class="results-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户名</th>
              <th>邮箱</th>
              <th>角色</th>
              <th>状态</th>
              <th>订阅类型</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.email }}</td>
              <td>
                <select v-model="user.role" @change="updateUserRole(user.id, user.role)" class="role-select">
                  <option value="ROLE_USER">普通用户</option>
                  <option value="ROLE_PREMIUM">高级用户</option>
                  <option value="ROLE_ADMIN">管理员</option>
                </select>
              </td>
              <td>
                <select v-model="user.status" @change="updateUserStatus(user.id, user.status)" class="status-select">
                  <option value="ACTIVE">活跃</option>
                  <option value="INACTIVE">禁用</option>
                </select>
              </td>
              <td>{{ user.subscriptionType }}</td>
              <td>{{ formatDate(user.createdTime) }}</td>
              <td>
                <button class="btn btn-danger" @click="deleteUser(user.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import request from '@/utils/request';

// 定义类型
interface User {
  id: number;
  username: string;
  email: string;
  role: string;
  status: string;
  subscriptionType: string;
  createdTime: string;
  lastLoginTime?: string;
}

interface SystemStats {
  totalUsers: number;
  activeUsers: number;
  totalQueries: number;
  totalFavorites: number;
}

// 响应式数据
const users = ref<User[]>([]);
const systemStats = ref<SystemStats>({
  totalUsers: 0,
  activeUsers: 0,
  totalQueries: 0,
  totalFavorites: 0
});
const loading = ref(false);
const error = ref('');

// 获取所有用户
const getAllUsers = async () => {
  loading.value = true;
  try {
    const response = await request.get('/api/admin/users');
    users.value = response;
  } catch (err: any) {
    error.value = err.message || '获取用户列表失败';
    console.error('获取用户列表错误:', err);
  } finally {
    loading.value = false;
  }
};

// 更新用户角色
const updateUserRole = async (userId: number, role: string) => {
  try {
    await request.put(`/admin/users/${userId}/role`, { role });
    showSuccessMessage('角色更新成功');
  } catch (err: any) {
    error.value = err.message || '更新角色失败';
    console.error('更新角色错误:', err);
  }
};

// 更新用户状态
const updateUserStatus = async (userId: number, status: string) => {
  try {
    await request.put(`/api/admin/users/${userId}/status`, { status });
    showSuccessMessage('状态更新成功');
  } catch (err: any) {
    error.value = err.message || '更新状态失败';
    console.error('更新状态错误:', err);
  }
};

// 获取系统统计数据
const getSystemStats = async () => {
  try {
    const response = await request.get('/admin/stats');
    systemStats.value = response;
  } catch (err: any) {
    console.error('获取统计数据错误:', err);
  }
};

// 删除用户
const deleteUser = async (userId: number) => {
  if (confirm('确定要删除这个用户吗？')) {
    try {
      await request.delete(`/api/admin/users/${userId}`);
      showSuccessMessage('用户删除成功');
      getAllUsers(); // 重新获取用户列表
    } catch (err: any) {
      error.value = err.message || '删除用户失败';
      console.error('删除用户错误:', err);
    }
  }
};

// 格式化日期
const formatDate = (dateString: string) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString();
};

// 显示成功消息
const showSuccessMessage = (message: string) => {
  // 这里可以使用Element Plus的ElMessage或者自定义的消息组件
  alert(message);
};

// 页面挂载时获取数据
onMounted(() => {
  getAllUsers();
  getSystemStats();
});
</script>

<style scoped>
.admin-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: var(--card-bg);
  border-radius: 20px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  border: 1px solid var(--border-color);
  transition: all 0.3s ease-in-out;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(255,127,80,0.15);
  border-color: rgba(255,127,80,0.3);
}

.stat-title {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: var(--primary-color);
}

.users-section {
  background: var(--card-bg);
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.08);
  border: 1px solid var(--border-color);
}

.section-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-container {
  overflow-x: auto;
}

.results-table {
  width: 100%;
  border-collapse: collapse;
}

.results-table th,
.results-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.results-table th {
  background-color: #FFF8F0;
  font-weight: bold;
  color: var(--text-primary);
}

.results-table tr:hover {
  background-color: #FFF5EE;
}

.role-select,
.status-select {
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: 16px;
  background: var(--input-bg);
  color: var(--text-primary);
  transition: all 0.3s ease-in-out;
}

.role-select:focus,
.status-select:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(255,127,80,0.15);
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease-in-out;
  font-weight: 500;
}

.btn-danger {
  background-color: var(--alert-error-bg);
  color: #E57373;
  border: 2px solid #FFB6C1;
}

.btn-danger:hover {
  background-color: #FFB6C1;
  color: white;
  transform: scale(1.05);
}
</style>
