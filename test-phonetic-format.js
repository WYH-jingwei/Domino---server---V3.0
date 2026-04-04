const axios = require('axios');

async function testPhoneticFormat() {
    const testText = 'The cat sat on the mat. The mouse ran under the chair. The cat chased the mouse. The mouse escaped.';

    console.log('=== 测试音标格式 ===\n');
    console.log('原文:', testText);
    console.log('原文长度:', testText.length);
    console.log('');

    try {
        const response = await axios.post('http://localhost:8080/queries', {
            text: testText
        });

        if (response.data.success) {
            const results = response.data.data;
            console.log('查询到的单词数量:', results.length);
            console.log('');

            console.log('=== 单词音标详情 ===');
            results.forEach((item, index) => {
                console.log(`${index + 1}. ${item.word} - UK: ${item.ukPhonetic || '-'} / US: ${item.usPhonetic || '-'}`);
            });
            console.log('');

            // 测试绘本上传接口
            console.log('=== 测试绘本上传接口 ===');
            const formData = new FormData();
            formData.append('file', new Blob([testText], { type: 'text/plain' }), 'test.txt');

            const bookResponse = await axios.post('http://localhost:8080/api/files/picture-book/upload', formData, {
                headers: {
                    'Content-Type': 'multipart/form-data'
                }
            });

            if (bookResponse.data.success) {
                console.log('文本:', bookResponse.data.text);
                console.log('音标:', bookResponse.data.phonetic);
                console.log('');

                // 分析分割逻辑
                const sentences = bookResponse.data.text.split('. ');
                const phonetics = bookResponse.data.phonetic.split('. ');

                console.log('=== 分割结果 ===');
                console.log('句子数量:', sentences.length);
                console.log('音标数量:', phonetics.length);
                console.log('');

                console.log('句子列表:');
                sentences.forEach((s, i) => console.log(`  ${i + 1}. "${s}"`));
                console.log('');

                console.log('音标列表:');
                phonetics.forEach((p, i) => console.log(`  ${i + 1}. "${p}"`));
            }
        }
    } catch (error) {
        console.error('测试失败:', error.message);
        if (error.response) {
            console.log('状态码:', error.response.status);
            console.log('响应数据:', error.response.data);
        }
    }
}

testPhoneticFormat();
