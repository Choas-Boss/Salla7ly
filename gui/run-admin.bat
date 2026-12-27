
@echo off
setlocal

cd /d "%~dp0"

echo Building Admin GUI...
call build.bat

if errorlevel 1 (
    echo Admin GUI build failed!
    pause
    exit /b 1
)

echo Preparing dependencies...
call mvn -q dependency:build-classpath -Dmdep.outputFile=classpath.txt

if errorlevel 1 (
    echo Failed to prepare dependencies!
    pause
    exit /b 1
)

if not exist classpath.txt (
    echo Dependency classpath file was not created!
    pause
    exit /b 1
)

set /p DEPENDENCY_CP=<classpath.txt

echo Starting Admin GUI...

java -Dsal7ly.api.baseUrl=http://localhost:5159 -cp "out;target\classes;%DEPENDENCY_CP%" sal7ly.AdminApp

pause
