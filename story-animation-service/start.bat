@echo off
chcp 65001 >nul
echo ========================================
echo 绘本动画生成微服务启动脚本
echo ========================================
echo.

cd /d "%~dp0"

echo 检查Java环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到Java环境，请先安装Java 17+
    pause
    exit /b 1
)

echo Java环境检查通过
echo.

echo 启动绘本动画生成微服务...
echo 服务地址: http://localhost:8001
echo API文档: http://localhost:8001/swagger-ui.html
echo.

mvn spring-boot:run

if %errorlevel% neq 0 (
    echo.
    echo [错误] 服务启动失败
    pause
    exit /b 1
)

pause
