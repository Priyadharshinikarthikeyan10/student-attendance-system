@echo off
echo ================================================
echo   Cleaning Build Artifacts
echo ================================================
echo.

call mvn clean

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ================================================
    echo   Clean Successful!
    echo ================================================
) else (
    echo.
    echo ================================================
    echo   Clean Failed
    echo ================================================
)

pause
