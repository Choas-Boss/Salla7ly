@echo off
setlocal
cd /d "%~dp0"

call build.bat
if errorlevel 1 (
    echo Client GUI build failed!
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
set JAVA_OPTS=-Dsal7ly.api.baseUrl=http://localhost:5159
if not "%SAL7LY_CITY_ID%"=="" set JAVA_OPTS=%JAVA_OPTS% -Dsal7ly.cityId=%SAL7LY_CITY_ID%

java -Dsal7ly.cityId=3 -cp "target\classes;%CP%" sal7ly.ClientApp

del classpath.txt
pause
