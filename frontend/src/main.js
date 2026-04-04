import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css' // ElementPlus样式必须导入
import './assets/tech-theme.css' // 导入主题样式
// 新增：导入axios并配置全局（可选，方便组件内直接使用$axios）
import axios from 'axios'

// 创建并挂载应用
const app = createApp(App);
app.use(router);       // 注册路由
app.use(ElementPlus); // 注册ElementPlus

// 配置axios全局实例（可选，兼容组件内this.$axios调用）
app.config.globalProperties.$axios = axios;
// 全局axios不设置baseURL，让组件使用自定义的request.js或手动处理路径

app.mount('#app');