const axios = require('axios');

class DominoTest {
    constructor() {
        this.baseUrl = 'http://localhost:8080';
        this.token = null;
        this.userId = null;
        this.username = null;
    }

    // 登录
    async login(username, password) {
        try {
            console.log('\n=== 测试登录 ===');
            const response = await axios.post(`${this.baseUrl}/auth/login`, {
                username,
                password
            });

            if (response.status === 200) {
                this.token = response.data.token;
                this.userId = response.data.id;
                this.username = response.data.username;
                console.log('✅ 登录成功！');
                console.log('用户ID:', this.userId);
                console.log('用户名:', this.username);
                console.log('Token获取成功');
                return true;
            } else {
                console.log('❌ 登录失败');
                return false;
            }
        } catch (error) {
            console.log('❌ 登录请求出错:', error.response?.data?.error || error.message);
            return false;
        }
    }

    // 创建带认证的axios实例
    getAuthAxios() {
        if (!this.token) {
            console.log('❌ 未登录，无法创建认证请求');
            return null;
        }

        return axios.create({
            baseURL: this.baseUrl,
            headers: {
                'Authorization': `Bearer ${this.token}`,
                'Content-Type': 'application/json'
            }
        });
    }

    // 测试音标查询
    async testPhoneticQuery(word) {
        const authAxios = this.getAuthAxios();
        if (!authAxios) return false;

        try {
            console.log('\n=== 测试音标查询 ===');
            console.log('查询单词:', word);
            
            const response = await authAxios.post('/api/phonetic/query', {
                words: word,
                userId: this.userId
            });

            if (response.status === 200 && response.data.success) {
                console.log('✅ 查询成功！');
                console.log('查询结果:', response.data.data);
                return true;
            } else {
                console.log('❌ 查询失败:', response.data?.message);
                return false;
            }
        } catch (error) {
            console.log('❌ 查询请求出错:', error.response?.data?.error || error.message);
            return false;
        }
    }

    // 测试收藏功能
    async testFavorite(word) {
        const authAxios = this.getAuthAxios();
        if (!authAxios) return false;

        try {
            console.log('\n=== 测试收藏功能 ===');
            console.log('收藏单词:', word);
            
            const response = await authAxios.post('/api/favorites', {
                userId: this.userId,
                word: word,
                phoneticData: JSON.stringify({
                    uk_phonetic: '/bɪɡ/',
                    us_phonetic: '/bɪɡ/'
                })
            });

            if (response.status === 200 && response.data.success) {
                console.log('✅ 收藏成功！');
                console.log('收藏结果:', response.data.data);
                return true;
            } else {
                console.log('❌ 收藏失败:', response.data?.message);
                return false;
            }
        } catch (error) {
            console.log('❌ 收藏请求出错:', error.response?.data?.error || error.message);
            return false;
        }
    }

    // 测试查询历史
    async testQueryHistory() {
        const authAxios = this.getAuthAxios();
        if (!authAxios) return false;

        try {
            console.log('\n=== 测试查询历史 ===');
            
            const response = await authAxios.get(`/api/history?userId=${this.userId}&page=1&size=10`);

            if (response.status === 200 && response.data.success) {
                console.log('✅ 获取查询历史成功！');
                console.log('历史记录数量:', response.data.data?.records?.length || 0);
                if (response.data.data?.records?.length > 0) {
                    console.log('最近一条记录:', response.data.data.records[0]);
                }
                return true;
            } else {
                console.log('❌ 获取查询历史失败:', response.data?.message);
                return false;
            }
        } catch (error) {
            console.log('❌ 获取历史请求出错:', error.response?.data?.error || error.message);
            return false;
        }
    }

    // 测试我的收藏
    async testMyFavorites() {
        const authAxios = this.getAuthAxios();
        if (!authAxios) return false;

        try {
            console.log('\n=== 测试我的收藏 ===');
            
            const response = await authAxios.get(`/api/favorites?userId=${this.userId}&page=1&size=10`);

            if (response.status === 200 && response.data.success) {
                console.log('✅ 获取我的收藏成功！');
                console.log('收藏数量:', response.data.data?.records?.length || 0);
                if (response.data.data?.records?.length > 0) {
                    console.log('最近一条收藏:', response.data.data.records[0]);
                }
                return true;
            } else {
                console.log('❌ 获取我的收藏失败:', response.data?.message);
                return false;
            }
        } catch (error) {
            console.log('❌ 获取收藏请求出错:', error.response?.data?.error || error.message);
            return false;
        }
    }

    // 完整测试流程
    async runAllTests() {
        console.log('开始Domino英语音标系统完整测试...');
        
        // 1. 登录
        const loginSuccess = await this.login('test_user', '123456');
        if (!loginSuccess) {
            console.log('\n❌ 登录失败，无法继续测试');
            return;
        }

        // 2. 测试音标查询
        const querySuccess = await this.testPhoneticQuery('big');
        if (!querySuccess) {
            console.log('\n❌ 音标查询失败');
        }

        // 3. 测试收藏功能
        const favoriteSuccess = await this.testFavorite('big');
        if (!favoriteSuccess) {
            console.log('\n❌ 收藏功能失败');
        }

        // 4. 测试查询历史
        const historySuccess = await this.testQueryHistory();
        if (!historySuccess) {
            console.log('\n❌ 查询历史功能失败');
        }

        // 5. 测试我的收藏
        const favoritesSuccess = await this.testMyFavorites();
        if (!favoritesSuccess) {
            console.log('\n❌ 我的收藏功能失败');
        }

        console.log('\n=== 测试完成 ===');
        console.log('登录:', loginSuccess ? '✅ 成功' : '❌ 失败');
        console.log('音标查询:', querySuccess ? '✅ 成功' : '❌ 失败');
        console.log('收藏功能:', favoriteSuccess ? '✅ 成功' : '❌ 失败');
        console.log('查询历史:', historySuccess ? '✅ 成功' : '❌ 失败');
        console.log('我的收藏:', favoritesSuccess ? '✅ 成功' : '❌ 失败');
    }
}

// 执行测试
const test = new DominoTest();
test.runAllTests();
