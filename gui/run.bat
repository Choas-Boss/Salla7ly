
@echo off
setlocal
cd /d "%~dp0"

call mvn -q dependency:build-classpath -Dmdep.outputFile=classpath.txt
if errorlevel 1 exit /b 1

set /p CP=<classpath.txt

java -cp "target\classes;%CP%" sal7ly.App

del classpath.txt
