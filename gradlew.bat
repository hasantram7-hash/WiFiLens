@echo off
setlocal
set DIR=%~dp0
if exist "%DIR%gradle\wrapper\gradle-wrapper.jar" (
    java -jar "%DIR%gradle\wrapper\gradle-wrapper.jar" %*
) else (
    where gradle >nul 2>nul
    if %errorlevel%==0 (
        gradle %*
    ) else (
        echo Error: gradle-wrapper.jar not found and 'gradle' is not on PATH.
        echo Open the project in Android Studio or install Gradle 8.9+.
        exit /b 1
    )
)
