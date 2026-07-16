@echo off
REM ============================================================
REM 邻鲜优选 本地开发一键启动（Windows 版 "Tmux Runbook"）
REM 后端、前台(web)、后台(admin) 各开一个独立命令行窗口，
REM 对应 Day3 PPT 改善项：把运行方式脚本化、可复现。
REM ============================================================
setlocal
set ROOT=%~dp0
set MAVEN=C:\apache-maven-3.9.9\bin\mvn.cmd
set MAVEN_OPTS=-Xmx512m -Xms128m -XX:MaxMetaspaceSize=128m

echo [linxian] 启动后端 (Spring Boot :8080) ...
start "linxian-backend" cmd /k "cd /d %ROOT%backend && %MAVEN% spring-boot:run -Dspring-boot.run.fork=false"

echo [linxian] 启动前台 C 端 (frontend/web) ...
start "linxian-web" cmd /k "cd /d %ROOT%frontend\web && npm install && npm run dev"

echo [linxian] 启动后台 B 端 (frontend/admin) ...
start "linxian-admin" cmd /k "cd /d %ROOT%frontend\admin && npm install && npm run dev"

echo.
echo 已打开 3 个窗口：
echo   - linxian-backend  : http://localhost:8080  (API + Swagger UI)
echo   - linxian-web      : http://localhost:5173  (C 端 H5)
echo   - linxian-admin    : http://localhost:5174  (B 端后台)
echo 关闭对应窗口即可停止对应服务。
endlocal
