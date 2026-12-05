@echo off
setlocal
where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java 25 or newer is required.
  exit /b 1
)
java -version
echo This project targets Minecraft 26.3 and Java 25.
where gradle >nul 2>nul
if errorlevel 1 (
  echo ERROR: Gradle 9.8.2 or newer is not on PATH.
  echo Open this folder as a Gradle project in IntelliJ IDEA, or install Gradle.
  exit /b 1
)
gradle --no-daemon --no-configuration-cache build
if errorlevel 1 exit /b 1
echo Build complete. See build\libs\advancement-hud-tracker-1.4.0.jar
endlocal
