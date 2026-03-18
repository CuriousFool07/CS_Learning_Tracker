@echo off
echo =============================================
echo  CS Learning Tracker — Start Backend
echo =============================================
echo.

cd /d "%~dp0backend"

echo [1/2] Building Spring Boot application...
call mvn clean package -DskipTests -q
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven build failed. Check output above.
    pause
    exit /b 1
)

echo [2/2] Starting Spring Boot on port 8080...
echo.
java -jar target\learning-tracker-0.0.1-SNAPSHOT.jar

pause
