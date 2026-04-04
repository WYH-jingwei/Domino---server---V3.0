# Domino 英语音标查询 - 前端项目

这是 Domino 英语音标查询程序的前端部分，采用 Vue.js 框架和科技感设计风格实现。

## 项目结构

```
frontend/
├── index.html          # 入口 HTML 文件
├── package.json        # 项目配置和依赖
├── vite.config.js      # Vite 配置文件
├── src/
│   ├── main.js         # 应用入口文件
│   ├── App.vue         # 根组件
│   ├── assets/
│   │   └── tech-theme.css  # 科技感主题样式
│   ├── components/     # 可复用组件（预留）
│   ├── views/          # 页面视图组件
│   │   ├── HomeView.vue
│   │   ├── LoginView.vue
│   │   ├── RegisterView.vue
│   │   ├── PhoneticSearchView.vue
│   │   ├── HistoryView.vue
│   │   ├── FavoritesView.vue
│   │   ├── ProfileView.vue
│   │   └── NotFoundView.vue
│   └── router/
│       └── index.js    # 路由配置
└── .gitignore          # Git 忽略规则
```

## 功能特点

- **科技感界面设计**：深色主题，蓝色科技光效，悬浮式交互元素
- **完整的用户系统**：登录、注册、个人中心
- **核心音标查询功能**：支持多单词批量查询，美式/英式音标展示
- **学习辅助功能**：单词收藏、搜索历史记录、单词发音
- **响应式设计**：适配各种屏幕尺寸的设备
- **交互反馈**：悬浮效果、动画过渡、状态提示

## 技术栈

- Vue.js 3
- Vue Router
- Element Plus
- Axios (API 调用)
- Vite (构建工具)

## 开发环境设置

### 前提条件

- Node.js 16.x 或更高版本
- npm 或 yarn 包管理器

### 安装依赖

```bash
# 使用 npm
npm install

# 或使用 yarn
yarn install
```

### 启动开发服务器

```bash
# 使用 npm
npm run dev

# 或使用 yarn
yarn dev
```

开发服务器将在 http://localhost:3000 启动。

### 构建生产版本

```bash
# 使用 npm
npm run build

# 或使用 yarn
yarn build
```

构建后的文件将位于 `dist` 目录中。

## 后端集成

前端默认通过 `/api` 代理访问后端 API，代理配置在 `vite.config.js` 文件中：

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080', // 后端服务地址
      changeOrigin: true,
      rewrite: (path) => path.replace(/^\/api/, '')
    }
  }
}
```

## 注意事项

1. 当前项目中的 API 调用已使用模拟数据实现，实际使用时需要连接到真实的后端服务
2. 用户数据暂存在浏览器的 localStorage 中，生产环境建议使用后端数据库存储
3. 前端项目需要与后端 Spring Boot 应用配合使用，以提供完整功能

## 许可证

保留所有权利。