@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (echo Compile failed. Install a JDK 11 or newer. & pause & exit /b)
start http://localhost:9090
java -cp out Main
pause
