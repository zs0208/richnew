# 测试游戏API的PowerShell脚本

# 注册用户1
Write-Host "注册用户 player1..."
$body1 = @{
    username = "player1"
    password = "123456"
} | ConvertTo-Json
try {
    $response1 = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -ContentType "application/json" -Body $body1
    Write-Host "用户1注册成功: $($response1.message)" -ForegroundColor Green
} catch {
    Write-Host "用户1注册失败: $($_.Exception.Message)" -ForegroundColor Red
}

# 注册用户2
Write-Host "`n注册用户 player2..."
$body2 = @{
    username = "player2"
    password = "123456"
} | ConvertTo-Json
try {
    $response2 = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -ContentType "application/json" -Body $body2
    Write-Host "用户2注册成功: $($response2.message)" -ForegroundColor Green
} catch {
    Write-Host "用户2注册失败: $($_.Exception.Message)" -ForegroundColor Red
}

# 登录用户1
Write-Host "`n登录用户 player1..."
$loginBody1 = @{
    username = "player1"
    password = "123456"
} | ConvertTo-Json
try {
    $login1 = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body $loginBody1
    Write-Host "用户1登录成功: $($login1.username)" -ForegroundColor Green
    Write-Host "钻石: $($login1.diamonds), 积分: $($login1.points)" -ForegroundColor Cyan
} catch {
    Write-Host "用户1登录失败: $($_.Exception.Message)" -ForegroundColor Red
}

# 登录用户2
Write-Host "`n登录用户 player2..."
$loginBody2 = @{
    username = "player2"
    password = "123456"
} | ConvertTo-Json
try {
    $login2 = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -ContentType "application/json" -Body $loginBody2
    Write-Host "用户2登录成功: $($login2.username)" -ForegroundColor Green
    Write-Host "钻石: $($login2.diamonds), 积分: $($login2.points)" -ForegroundColor Cyan
} catch {
    Write-Host "用户2登录失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n测试完成！"
