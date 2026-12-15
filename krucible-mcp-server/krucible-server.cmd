@echo off
setlocal enabledelayedexpansion

set "HERE=%~dp0"
set "DIST_HOME=%KRUCIBLE_DIST_HOME%"
if "%DIST_HOME%"=="" set "DIST_HOME=%HERE%.."

set "JAVA_BIN=%KRUCIBLE_JAVA%"
if "%JAVA_BIN%"=="" if not "%JAVA_HOME%"=="" set "JAVA_BIN=%JAVA_HOME%\bin\java.exe"
if "%JAVA_BIN%"=="" set "JAVA_BIN=java"

if not exist "%DIST_HOME%\lib\krucible-mcp-server.jar" (
  echo error: krucible-mcp-server.jar not found under "%DIST_HOME%\lib" 1>&2
  exit /b 1
)

"%JAVA_BIN%" -Dfile.encoding=UTF-8 -Djava.awt.headless=true -cp "%DIST_HOME%\lib\krucible-mcp-server.jar;%DIST_HOME%\lib\deps\*" ai.kompile.krucible.mcp.KrucibleMcpServerApplication %*
exit /b %ERRORLEVEL%
