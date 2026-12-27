@echo off
setlocal
cd /d "%~dp0"

call build.bat

if errorlevel 1 (
    echo Admin GUI build failed!
    pause
    exit /b 1
)

java -Dsal7ly.api.baseUrl=http://localhost:5159 -cp "out;target\classes" sal7ly.AdminApp

pause