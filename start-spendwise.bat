@echo off
cd /d "%~dp0backend"
start "SpendWise Backend" cmd /k "mvn spring-boot:run"
timeout /t 12 /nobreak >nul
start http://localhost:8080/index.html
