const axios = require('axios');

// 测试获取所有用户，看看数据库中是否存在test_user
async function testDatabase() {
    try {
        // 注意：这里假设获取所有用户的接口是公开的，如果不是，可能需要先登录
        const response = await axios.get('http://localhost:8080/api/users');
        console.log('获取所有用户成功:', response.data);
    } catch (error) {
        console.error('获取所有用户失败:', error.response?.data || error.message);
        
        // 尝试使用管理员账号登录
        try {
            const loginResponse = await axios.post('http://localhost:8080/auth/login', {
                username: 'admin',
                password: '123456'
            });
            console.log('管理员登录成功:', loginResponse.data);
            
            // 使用管理员token获取所有用户
            const token = loginResponse.data.token;
            const usersResponse = await axios.get('http://localhost:8080/api/users', {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });
            console.log('使用管理员token获取所有用户成功:', usersResponse.data);
        } catch (loginError) {
            console.error('管理员登录失败:', loginError.response?.data || loginError.message);
        }
    }
}

testDatabase();
