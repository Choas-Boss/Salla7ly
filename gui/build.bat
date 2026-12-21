@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 8 -encoding UTF-8 -d out @sources.txt
del sources.txt
xcopy assets out\assets /E /I /Y >nul
echo built -^> out\
