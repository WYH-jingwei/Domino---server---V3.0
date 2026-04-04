@echo off
chcp 65001 >nul
echo ========================================
echo 绘本动画生成微服务API测试脚本
echo ========================================
echo.

set BASE_URL=http://localhost:8001/api/v1/animation

echo [1/6] 测试健康检查...
curl -s %BASE_URL%/health
echo.
echo.

echo [2/6] 测试获取支持的动画风格...
curl -s %BASE_URL%/styles
echo.
echo.

echo [3/6] 测试获取支持的动画质量...
curl -s %BASE_URL%/qualities
echo.
echo.

echo [4/6] 测试文本分析...
curl -s -X POST %BASE_URL%/analyze ^
  -H "Content-Type: application/json" ^
  -d "{\"text\": \"The cat sat on the mat. It was very happy.\"}"
echo.
echo.

echo [5/6] 测试文本-动画对齐...
curl -s -X POST %BASE_URL%/align ^
  -H "Content-Type: application/json" ^
  -d "{\"text\": \"The cat sat on the mat.\", \"duration\": 10, \"fps\": 30}"
echo.
echo.

echo [6/6] 测试生成文本动画...
curl -s -X POST %BASE_URL%/generate ^
  -H "Content-Type: application/json" ^
  -d "{\"text\": \"The cat sat on the mat. It was very happy.\", \"style\": \"CARTOON\", \"quality\": \"MEDIUM\", \"duration\": 10, \"fps\": 30}"
echo.
echo.

echo ========================================
echo 测试完成
echo ========================================
pause
