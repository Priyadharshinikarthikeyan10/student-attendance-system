@echo off
echo ================================================
echo   Building Project (Clean Compile)
echo ================================================
echo.

call mvn clean compile

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================
    echo   Build Successful!
    echo ================================================
) else (
    echo.
    echo ================================================
    echo   Build Failed - Check errors above
    echo ================================================
)

pause
