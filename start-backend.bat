@echo off
setlocal

echo 正在启动后端Spring Boot服务...

REM 切换到后端目录
cd /d "%~dp0Domino - server"

REM 检查Java是否安装
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误：未找到java，请确保JDK已安装并添加到环境变量中。
    pause
    exit /b 1
)

REM 启动Spring Boot应用
echo 正在启动Spring Boot应用...
.\mvnw spring-boot:run

if %errorlevel% neq 0 (
    echo 错误：后端服务启动失败，请检查错误信息。
    pause
    exit /b 1
)

endlocal