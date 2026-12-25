@echo off
setlocal
cd /d "%~dp0"

call build.bat
if errorlevel 1 (
    echo Admin GUI build failed!
    pause
    exit /b 1
)

call mvn -q dependency:build-classpath -Dmdep.outputFile=classpath.txt
if errorlevel 1 (
    echo Failed to prepare dependencies!
    pause
    exit /b 1
)

set /p CP=<classpath.txt
java -Dsal7ly.api.baseUrl=http://localhost:5159 -cp "target\classes;%CP%" sal7ly.AdminApp

del classpath.txt
pause
