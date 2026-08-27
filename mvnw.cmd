@echo off
@REM ----------------------------------------------------------------------------
@REM Maven Wrapper Script for Email Spam Detection System
@REM ----------------------------------------------------------------------------

setlocal

set "PROJECT_DIR=%~dp0"
set "MAVEN_HOME=%PROJECT_DIR%maven\apache-maven-3.9.6"
set "MVN_EXEC=%MAVEN_HOME%\bin\mvn.cmd"

if exist "%MVN_EXEC%" (
    call "%MVN_EXEC%" %*
    exit /b %ERRORLEVEL%
)

where mvn >nul 2>nul
if %ERRORLEVEL% equ 0 (
    mvn %*
    exit /b %ERRORLEVEL%
)

echo [ERROR] Maven not found! Please ensure Maven or Java is installed.
exit /b 1
