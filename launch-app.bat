@echo off
echo =====================================
echo   CS Learning Tracker Launcher
echo =====================================

echo Starting Backend. This could take 10-15 seconds...
echo Do not close the app now or else TMKBFJ...
timeout /t 3 >nul
start cmd /k "cd backend && mvn spring-boot:run"

timeout /t 15 >nul

echo Starting Frontend server.
start cmd /k "cd frontend && python -m http.server 5500"

timeout /t 2 >nul

echo Opening App...
start http://localhost:5500

echo App started successfully!
pause