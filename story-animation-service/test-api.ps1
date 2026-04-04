# 绘本动画生成微服务API测试脚本 (PowerShell版本)
$ErrorActionPreference = "Stop"

$BASE_URL = "http://localhost:8001/api/v1/animation"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "绘本动画生成微服务API测试脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/6] 测试健康检查..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$BASE_URL/health" -Method Get
    $response | ConvertTo-Json
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "[2/6] 测试获取支持的动画风格..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$BASE_URL/styles" -Method Get
    $response | ConvertTo-Json
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "[3/6] 测试获取支持的动画质量..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$BASE_URL/qualities" -Method Get
    $response | ConvertTo-Json
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "[4/6] 测试文本分析..." -ForegroundColor Yellow
try {
    $body = @{
        text = "The cat sat on the mat. It was very happy."
    } | ConvertTo-Json
    $response = Invoke-RestMethod -Uri "$BASE_URL/analyze" -Method Post -Body $body -ContentType "application/json"
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "[5/6] 测试文本-动画对齐..." -ForegroundColor Yellow
try {
    $body = @{
        text = "The cat sat on the mat."
        duration = 10
        fps = 30
    } | ConvertTo-Json
    $response = Invoke-RestMethod -Uri "$BASE_URL/align" -Method Post -Body $body -ContentType "application/json"
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "[6/6] 测试生成文本动画..." -ForegroundColor Yellow
try {
    $body = @{
        text = "The cat sat on the mat. It was very happy."
        style = "CARTOON"
        quality = "MEDIUM"
        duration = 10
        fps = 30
    } | ConvertTo-Json
    $response = Invoke-RestMethod -Uri "$BASE_URL/generate" -Method Post -Body $body -ContentType "application/json"
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "错误: $_" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "按任意键退出..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
