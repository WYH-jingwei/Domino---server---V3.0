# Domino服务管理器 PowerShell版本
# 功能：启动、停止、查看状态和重启服务

$FRONTEND_PORT = 5173
$BACKEND_PORT = 8080
$FRONTEND_DIR = "c:\Code\Javaweb课设（Domino）\Domino - server\frontend"
$BACKEND_DIR = "c:\Code\Javaweb课设（Domino）\Domino - server\Domino - server"

function Show-Menu {
    Clear-Host
    Write-Host "===============================================" -ForegroundColor Green
    Write-Host "           Domino Service Manager v1.0" -ForegroundColor Green
    Write-Host "===============================================" -ForegroundColor Green
    Write-Host "1. Start all services" -ForegroundColor Cyan
    Write-Host "2. Stop all services" -ForegroundColor Cyan
    Write-Host "3. Check service status" -ForegroundColor Cyan
    Write-Host "4. Restart all services" -ForegroundColor Cyan
    Write-Host "5. Exit" -ForegroundColor Cyan
    Write-Host "===============================================" -ForegroundColor Green
}

function Start-AllServices {
    Write-Host "Starting all services..." -ForegroundColor Yellow
    Write-Host ""
    
    # 启动前端服务
    Write-Host "Starting frontend Vue service..." -ForegroundColor Cyan
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c cd /d `"$FRONTEND_DIR`" && npm run dev" -WindowStyle Minimized -WorkingDirectory $FRONTEND_DIR
    Write-Host "Frontend service started, please check status after 3-5 seconds..." -ForegroundColor Green
    Start-Sleep -Seconds 3
    
    # 启动后端服务
    Write-Host "Starting backend Spring Boot service..." -ForegroundColor Cyan
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c cd /d `"$BACKEND_DIR`" && .\mvnw spring-boot:run" -WindowStyle Minimized -WorkingDirectory $BACKEND_DIR
    Write-Host "Backend service started, please check status after 5-10 seconds..." -ForegroundColor Green
    Start-Sleep -Seconds 5
    
    Write-Host "All services started successfully!" -ForegroundColor Green
    Read-Host "Press Enter to continue..."
}

function Stop-AllServices {
    Write-Host "Stopping all services..." -ForegroundColor Yellow
    Write-Host ""
    
    # 停止前端服务
    Write-Host "Stopping frontend Vue service..." -ForegroundColor Cyan
    $frontendProcesses = netstat -ano | Select-String ":$FRONTEND_PORT.*LISTENING"
    foreach ($process in $frontendProcesses) {
        $pid = $process.ToString().Split(' ')[-1]
        try {
            Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
            Write-Host "Frontend service stopped (PID: $pid)" -ForegroundColor Green
        } catch {
            Write-Host "Failed to stop frontend service (PID: $pid)" -ForegroundColor Red
        }
    }
    
    # 停止后端服务
    Write-Host "Stopping backend Spring Boot service..." -ForegroundColor Cyan
    $backendProcesses = netstat -ano | Select-String ":$BACKEND_PORT.*LISTENING"
    foreach ($process in $backendProcesses) {
        $pid = $process.ToString().Split(' ')[-1]
        try {
            Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
            Write-Host "Backend service stopped (PID: $pid)" -ForegroundColor Green
        } catch {
            Write-Host "Failed to stop backend service (PID: $pid)" -ForegroundColor Red
        }
    }
    
    # 停止相关的cmd窗口
    Get-Process | Where-Object {$_.MainWindowTitle -like "*Domino Frontend*"} | Stop-Process -Force -ErrorAction SilentlyContinue
    Get-Process | Where-Object {$_.MainWindowTitle -like "*Domino Backend*"} | Stop-Process -Force -ErrorAction SilentlyContinue
    
    Write-Host "All services stopped successfully!" -ForegroundColor Green
    Read-Host "Press Enter to continue..."
}

function Check-ServiceStatus {
    Write-Host "Checking service status..." -ForegroundColor Yellow
    Write-Host ""
    
    # 检查前端服务状态
    Write-Host "Frontend Vue service status:" -ForegroundColor Cyan
    $frontendProcesses = netstat -ano | Select-String ":$FRONTEND_PORT.*LISTENING"
    if ($frontendProcesses) {
        Write-Host "[✓] Frontend service is running (Port: $FRONTEND_PORT)" -ForegroundColor Green
        foreach ($process in $frontendProcesses) {
            $pid = $process.ToString().Split(' ')[-1]
            Write-Host "    PID: $pid" -ForegroundColor Green
        }
    } else {
        Write-Host "[✗] Frontend service is not running" -ForegroundColor Red
    }
    
    Write-Host ""
    
    # 检查后端服务状态
    Write-Host "Backend Spring Boot service status:" -ForegroundColor Cyan
    $backendProcesses = netstat -ano | Select-String ":$BACKEND_PORT.*LISTENING"
    if ($backendProcesses) {
        Write-Host "[✓] Backend service is running (Port: $BACKEND_PORT)" -ForegroundColor Green
        foreach ($process in $backendProcesses) {
            $pid = $process.ToString().Split(' ')[-1]
            Write-Host "    PID: $pid" -ForegroundColor Green
        }
    } else {
        Write-Host "[✗] Backend service is not running" -ForegroundColor Red
    }
    
    Write-Host ""
    Write-Host "Service status check completed!" -ForegroundColor Green
    Read-Host "Press Enter to continue..."
}

function Restart-AllServices {
    Write-Host "Restarting all services..." -ForegroundColor Yellow
    Write-Host ""
    Stop-AllServices
    Start-Sleep -Seconds 2
    Start-AllServices
}

# 主菜单循环
while ($true) {
    Show-Menu
    $choice = Read-Host "Please choose an operation (1-5)"
    
    switch ($choice) {
        "1" { Start-AllServices }
        "2" { Stop-AllServices }
        "3" { Check-ServiceStatus }
        "4" { Restart-AllServices }
        "5" { 
            Write-Host "Exiting service manager..." -ForegroundColor Yellow
            Start-Sleep -Seconds 1
            break 
        }
        default { 
            Write-Host "Invalid choice, please try again." -ForegroundColor Red
            Read-Host "Press Enter to continue..."
        }
    }
    
    if ($choice -eq "5") {
        break
    }
}