@echo off
echo ========================================
echo 大富翁游戏 - 快速启动和测试
echo ========================================
echo.

echo [1/3] 清理并重新编译...
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo 编译失败！
    pause
    exit /b 1
)

echo.
echo [2/3] 启动应用服务器...
echo 服务器将在 http://localhost:8080 启动
echo.
echo 提示：
echo - 桌面浏览器访问: http://localhost:8080
echo - 手机访问: 使用电脑的局域网IP地址
echo - 按 Ctrl+C 停止服务器
echo.

java -jar target\richman-game-1.0.0.jar

if %errorlevel% neq 0 (
    echo.
    echo 服务器启动失败！
    pause
    exit /b 1
)

pause
