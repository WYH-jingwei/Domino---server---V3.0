const axios = require('axios');

async function testLogin() {
    const loginUrl = 'http://localhost:8080/auth/login';
    const testCase = { username: 'test_user', password: '123456' };

    try {
        console.log('开始测试登录...');
        console.log('测试账号:', testCase);
        
        const response = await axios.post(loginUrl, testCase);
        
        if (response.status === 200) {
            console.log('✅ 登录成功！');
            console.log('响应数据:', response.data);
            return response.data;
        } else {
            console.log('❌ 登录失败，状态码:', response.status);
            console.log('响应数据:', response.data);
            return null;
        }
    } catch (error) {
        console.log('❌ 登录请求出错:');
        if (error.response) {
            console.log('状态码:', error.response.status);
            console.log('响应数据:', error.response.data);
            console.log('响应头:', error.response.headers);
        } else if (error.request) {
            console.log('请求已发送但没有收到响应:', error.request);
        } else {
            console.log('请求配置错误:', error.message);
        }
        return null;
    }
}

// 执行测试
testLogin();
