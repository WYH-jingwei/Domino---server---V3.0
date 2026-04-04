const axios = require('axios');

// 测试音标查询API
async function testPhoneticQuery() {
    try {
        const response = await axios.post('http://localhost:8080/queries', 
            { text: 'hello world' },
            { params: { userId: 25 } }
        );
        console.log('音标查询API响应:', response.data);
        return response.data;
    } catch (error) {
        console.error('音标查询API请求失败:', error.response?.data || error.message);
        return null;
    }
}

// 测试收藏功能API
async function testFavorite() {
    try {
        // 先查询一个单词
        const queryResponse = await axios.post('http://localhost:8080/queries', 
            { text: 'test' },
            { params: { userId: 25 } }
        );
        
        if (queryResponse.data.success && queryResponse.data.data.length > 0) {
            const word = queryResponse.data.data[0].word;
            
            // 测试添加收藏
            const favoriteResponse = await axios.post('http://localhost:8080/queries/favorite', 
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
                { params: { userId: 25 } }
            );
            console.log('添加收藏API响应:', favoriteResponse.data);
            
            // 测试获取收藏列表
            const favoritesResponse = await axios.get('http://localhost:8080/queries/favorites', 
                { params: { userId: 25 } }
            );
            console.log('获取收藏列表API响应:', favoritesResponse.data);
            
            // 测试取消收藏
            const unfavoriteResponse = await axios.delete('http://localhost:8080/queries/favorite', 
                { 
                    data: { word: word }, 
                    params: { userId: 25 } 
                }
            );
            console.log('取消收藏API响应:', unfavoriteResponse.data);
        }
    } catch (error) {
        console.error('收藏功能API请求失败:', error.response?.data || error.message);
    }
}

// 测试查询历史API
async function testHistory() {
    try {
        const response = await axios.get('http://localhost:8080/queries/history', 
            { params: { userId: 25, pageNum: 1, pageSize: 10 } }
        );
        console.log('查询历史API响应:', response.data);
    } catch (error) {
        console.error('查询历史API请求失败:', error.response?.data || error.message);
    }
}

// 运行所有测试
async function runAllTests() {
    console.log('开始测试音标查询API...');
    await testPhoneticQuery();
    
    console.log('\n开始测试收藏功能API...');
    await testFavorite();
    
    console.log('\n开始测试查询历史API...');
    await testHistory();
}

runAllTests();
