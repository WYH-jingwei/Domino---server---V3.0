// src/utils/request.js
import axios from 'axios';

// 兼容处理：如果没装Element Plus，用alert替代
const showErrorMsg = (msg) => {
    import('element-plus')
        .then(({ ElMessage }) => {
            ElMessage.error(msg);
        })
        .catch(() => {
            alert(msg);
        });
};

// 创建axios实例
const request = axios.create({
    baseURL: '/', // 使用相对路径，配合Vite代理
    timeout: 60000 // 增加到1分钟，处理大文件和API调用
});

// 请求拦截器：携带Token
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器：统一处理错误
request.interceptors.response.use(
    response => {
        // 如果是 Blob 响应（文件下载），返回完整的响应对象
        // 这样可以保留 headers 信息，用于获取文件名和类型
        if (response.config.responseType === 'blob') {
            return response;
        }
        // 对于普通 JSON 响应，直接返回响应体
        return response.data;
    },
    error => {
        // 统一处理不同的错误响应格式
        let msg = '请求失败';
        
        if (error.response?.data) {
            const data = error.response.data;
            
            // 处理 Blob 错误响应
            if (data instanceof Blob) {
                return new Promise((resolve, reject) => {
                    const reader = new FileReader();
                    reader.onload = () => {
                        try {
                            const errorText = JSON.parse(reader.result);
                            msg = errorText.message || errorText.error || '请求失败';
                            showErrorMsg(msg);
                            reject(error);
                        } catch (e) {
                            msg = '请求失败';
                            showErrorMsg(msg);
                            reject(error);
                        }
                    };
                    reader.onerror = () => {
                        msg = '请求失败';
                        showErrorMsg(msg);
                        reject(error);
                    };
                    reader.readAsText(data);
                });
            }
            // 处理 ErrorResponse 格式（包含 message 字段）
            else if (data.message) {
                msg = data.message;
            }
            // 处理 Map 格式（包含 error 字段）
            else if (data.error) {
                msg = data.error;
            }
            // 处理字符串格式的错误
            else if (typeof data === 'string') {
                msg = data;
            }
        }
        
        showErrorMsg(msg); // 弹错误提示
        return Promise.reject(error);
    }
);

export default request;
