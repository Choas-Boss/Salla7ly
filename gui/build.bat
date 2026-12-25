
@echo off
setlocal
cd /d "%~dp0"

call mvn clean compile

if errorlevel 1 (
    echo Build failed!
    exit /b 1
)

echo Build successful!
