const axios = require('axios');

// 配置基本URL
const API_BASE_URL = 'http://localhost:8080';

// 创建axios实例
const apiClient = axios.create({
    baseURL: API_BASE_URL,
    timeout: 5000
});

// 测试登录并获取token
async function testLogin() {
    try {
        const response = await axios.post(`${API_BASE_URL}/auth/login`, {
            username: 'test_user',
            password: '123456'
        });
        console.log('登录API响应:', response.data);
        return response.data;
    } catch (error) {
        console.error('登录API请求失败:');
        console.error('错误类型:', typeof error);
        console.error('错误对象:', error);
        console.error('响应数据:', error.response?.data);
        console.error('响应状态:', error.response?.status);
        console.error('错误消息:', error.message);
        return null;
    }
}

// 测试音标查询API
async function testPhoneticQuery(token, userId) {
    try {
        const response = await apiClient.post('/queries', 
            { text: 'hello world' },
            {
                params: { userId: userId },
                headers: { Authorization: `Bearer ${token}` }
            }
        );
        console.log('音标查询API响应:', response.data);
        return response.data;
    } catch (error) {
        console.error('音标查询API请求失败:', error.response?.data || error.message);
        return null;
    }
}

// 测试收藏功能API
async function testFavorite(token, userId) {
    try {
        // 先查询一个单词
        const queryResponse = await apiClient.post('/queries', 
            { text: 'test' },
            {
                params: { userId: userId },
                headers: { Authorization: `Bearer ${token}` }
            }
        );
        
        if (queryResponse.data.success && queryResponse.data.data.length > 0) {
            const word = queryResponse.data.data[0].word;
            
            // 测试添加收藏
            const favoriteResponse = await apiClient.post('/queries/favorite', 
                { 
                    word: word, 
                    phoneticData: JSON.stringify({ 
                        phoneticUs: "test-us", 
                        phoneticUk: "test-uk", 
                        example: "This is a test."
                    }), 
                    category: "默认", 
                    remark: ""
                },
                {
                    params: { userId: userId },
                    headers: { Authorization: `Bearer ${token}` }
                }
            );
            console.log('添加收藏API响应:', favoriteResponse.data);
            
            // 测试获取收藏列表
            const favoritesResponse = await apiClient.get('/queries/favorites', 
                {
                    params: { userId: userId },
                    headers: { Authorization: `Bearer ${token}` }
                }
            );
            console.log('获取收藏列表API响应:', favoritesResponse.data);
            
            // 测试取消收藏
            const unfavoriteResponse = await apiClient.delete('/queries/favorite', 
                {
                    data: { word: word }, 
                    params: { userId: userId },
                    headers: { Authorization: `Bearer ${token}` }
                }
            );
            console.log('取消收藏API响应:', unfavoriteResponse.data);
        }
    } catch (error) {
        console.error('收藏功能API请求失败:', error.response?.data || error.message);
    }
}

// 测试查询历史API
async function testHistory(token, userId) {
    try {
        const response = await apiClient.get('/queries/history', 
            {
                params: { userId: userId, pageNum: 1, pageSize: 10 },
                headers: { Authorization: `Bearer ${token}` }
            }
        );
        console.log('查询历史API响应:', response.data);
    } catch (error) {
        console.error('查询历史API请求失败:', error.response?.data || error.message);
    }
}

// 运行所有测试
async function runAllTests() {
    // 先登录获取token
    const loginResult = await testLogin();
    
    if (loginResult && loginResult.token) {
        const { token, id } = loginResult;
        console.log('\n获取到token:', token);
        console.log('用户ID:', id);
        
        console.log('\n开始测试音标查询API...');
        await testPhoneticQuery(token, id);
        
        console.log('\n开始测试收藏功能API...');
        await testFavorite(token, id);
        
        console.log('\n开始测试查询历史API...');
        await testHistory(token, id);
    } else {
        console.error('登录失败，无法进行后续测试');
    }
}

runAllTests();
