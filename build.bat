@echo off
setlocal
title SomeMaintance Build

if exist gradlew.bat (
    call gradlew.bat clean build
) else (
    where gradle >nul 2>nul
    if errorlevel 1 (
        echo [ERROR] Gradle was not found.
        echo Install Gradle 8.10.2+ or generate the wrapper with: gradle wrapper --gradle-version 8.10.2
        pause
        exit /b 1
    )
    call gradle clean build
)
if errorlevel 1 (
    echo.
    echo [ERROR] Build failed. Review the output above.
    pause
    exit /b 1
)
echo.
echo [SUCCESS] Build completed.
echo Bukkit-compatible JAR: platforms\bukkit\build\libs\
pause
