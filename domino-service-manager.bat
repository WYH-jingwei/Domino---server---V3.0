@echo off
title Domino Service Manager
setlocal enabledelayedexpansion

set "FRONTEND_PORT=3000"
set "BACKEND_PORT=8080"
set "STORY_SERVICE_PORT=8001"
set "FRONTEND_DIR=%~dp0frontend"
set "BACKEND_DIR=%~dp0Domino - server"
set "STORY_SERVICE_DIR=%~dp0story-animation-service"

:menu
cls
echo ===============================================
echo           Domino Service Manager v1.2
echo ===============================================
echo 1. Start all services
echo 2. Stop all services
echo 3. Check service status
echo 4. Restart all services
echo 5. Exit
echo ===============================================
set /p choice=Please choose an operation (1-5): 

if "%choice%"=="1" goto start_all
if "%choice%"=="2" goto stop_all
if "%choice%"=="3" goto check_status
if "%choice%"=="4" goto restart_all
if "%choice%"=="5" goto end
echo Invalid choice, please try again.
pause
goto menu

:start_all
echo Starting all services...
echo.

echo Starting frontend Vue service...
start "Domino Frontend" /min cmd /c "cd /d ""%FRONTEND_DIR%"" && npm run dev"
echo Frontend service started...
timeout /t 3 /nobreak >nul

echo Starting Story Animation Service...
start "Domino Story Animation Service" /min cmd /c "cd /d ""%STORY_SERVICE_DIR%"" && java -jar target\story-animation-service-1.0.0.jar"
echo Story Animation Service started...
timeout /t 3 /nobreak >nul

echo Starting Backend Spring Boot service...
start "Domino Backend" /min cmd /c "cd /d ""%BACKEND_DIR%"" && .\mvnw spring-boot:run"
echo Backend service started...
timeout /t 5 /nobreak >nul

echo All services started command issued!
pause
goto menu

:stop_all
echo Stopping all services...
echo.

echo Stopping frontend Vue service...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%FRONTEND_PORT% ^| findstr LISTENING') do (
    taskkill /pid %%a /f >nul 2>nul
    echo Frontend service stopped (PID: %%a)
)

echo Stopping Story Animation Service...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%STORY_SERVICE_PORT% ^| findstr LISTENING') do (
    taskkill /pid %%a /f >nul 2>nul
    echo Story Animation Service stopped (PID: %%a)
)

echo Stopping Backend Spring Boot service...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%BACKEND_PORT% ^| findstr LISTENING') do (
    taskkill /pid %%a /f >nul 2>nul
    echo Backend service stopped (PID: %%a)
)

taskkill /fi "WINDOWTITLE eq Domino Frontend" /f >nul 2>nul
taskkill /fi "WINDOWTITLE eq Domino Backend" /f >nul 2>nul
taskkill /fi "WINDOWTITLE eq Domino Story Animation Service" /f >nul 2>nul
taskkill /fi "WINDOWTITLE eq Domino Animation Export Service" /f >nul 2>nul

echo All services stopped successfully!
pause
goto menu

:check_status
echo Checking service status...
echo.

echo Frontend Vue service status:
netstat -ano | findstr :%FRONTEND_PORT% | findstr LISTENING >nul
if %errorlevel% equ 0 (
    echo [OK] Frontend service is running (Port: %FRONTEND_PORT%)
) else (
    echo [XX] Frontend service is not running
)

echo Story Animation Service status:
netstat -ano | findstr :%STORY_SERVICE_PORT% | findstr LISTENING >nul
if %errorlevel% equ 0 (
    echo [OK] Story Animation Service is running (Port: %STORY_SERVICE_PORT%)
) else (
    echo [XX] Story Animation Service is not running
)

echo Backend Spring Boot service status:
netstat -ano | findstr :%BACKEND_PORT% | findstr LISTENING >nul
if %errorlevel% equ 0 (
    echo [OK] Backend service is running (Port: %BACKEND_PORT%)
) else (
    echo [XX] Backend service is not running
)

echo.
pause
goto menu

:restart_all
echo Restarting all services...
echo.
call :stop_all
timeout /t 2 /nobreak >nul
call :start_all
goto menu

:end
echo Exiting service manager...
timeout /t 1 /nobreak >nul
endlocal
exit