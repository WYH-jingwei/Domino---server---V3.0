@echo off
setlocal

echo 正在启动前端Vue服务...

REM 切换到前端目录
cd /d "%~dp0frontend"

REM 检查npm是否安装
where npm >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误：未找到npm，请确保Node.js已安装并添加到环境变量中。
    pause
    exit /b 1
)

REM 启动开发服务器
echo 正在启动Vite开发服务器...
npm run dev

if %errorlevel% neq 0 (
    echo 错误：前端服务启动失败，请检查错误信息。
    pause
    exit /b 1
)

endlocal