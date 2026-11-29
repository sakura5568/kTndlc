@echo off
setlocal
cd /d "%~dp0"
echo [kTndlc] Checking Java 21...
java -version
if errorlevel 1 (echo Java is missing. Install JDK 21 first.& pause & exit /b 1)
where gradle >nul 2>nul
if errorlevel 1 (echo Gradle 8.10.2 was not found. Install Gradle and add it to PATH, or use GitHub Actions cloud build.& pause & exit /b 1)
echo [kTndlc] Building source...
gradle --version
if errorlevel 1 (pause & exit /b 1)
gradle --no-daemon clean build
if errorlevel 1 (echo Build failed. Send the complete error log for diagnosis.& pause & exit /b 1)
echo Build complete. Check build\libs\ for ktndlc-client-1.3.7.jar
pause
