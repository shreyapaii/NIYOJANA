@REM ----------------------------------------------------------------------------
@REM NIYOJANA Maven Wrapper Script for Windows (Portable)
@REM Resolves JAVA_HOME from environment or user registry (JDK 21+)
@REM ----------------------------------------------------------------------------
@echo off
setlocal enabledelayedexpansion

REM 1. Check User Registry for latest configured JAVA_HOME if not already pointing to Java 21
for /f "tokens=2*" %%A in ('reg query "HKCU\Environment" /v JAVA_HOME 2^>nul') do (
  if exist "%%B\bin\java.exe" set "JAVA_HOME=%%B"
)

REM 2. Verify JAVA_HOME
if defined JAVA_HOME (
  if exist "%JAVA_HOME%\bin\java.exe" (
    set "PATH=%JAVA_HOME%\bin;%PATH%"
    goto :find_maven
  )
)

REM 3. Check if java is in PATH
where java.exe >nul 2>&1
if %ERRORLEVEL% equ 0 goto :find_maven

echo ERROR: Java environment not found. Please set JAVA_HOME to a valid JDK 21+ installation.
exit /b 1

:find_maven
set "MVN_EXEC="

if defined MAVEN_HOME if exist "%MAVEN_HOME%\bin\mvn.cmd" set "MVN_EXEC=%MAVEN_HOME%\bin\mvn.cmd"
if not defined MVN_EXEC if defined M2_HOME if exist "%M2_HOME%\bin\mvn.cmd" set "MVN_EXEC=%M2_HOME%\bin\mvn.cmd"

if not defined MVN_EXEC (
  for %%X in (mvn.cmd) do (
    if not "%%~$PATH:X"=="" set "MVN_EXEC=%%~$PATH:X"
  )
)

if not defined MVN_EXEC (
  for %%X in (mvn.bat) do (
    if not "%%~$PATH:X"=="" set "MVN_EXEC=%%~$PATH:X"
  )
)

if not defined MVN_EXEC (
  if exist "C:\Program Files\TMCBeans\java\maven\bin\mvn.cmd" (
    set "MVN_EXEC=C:\Program Files\TMCBeans\java\maven\bin\mvn.cmd"
  )
)

if not defined MVN_EXEC (
  echo ERROR: Maven not found in PATH or MAVEN_HOME / M2_HOME.
  exit /b 1
)

call "%MVN_EXEC%" %*
set "MAVEN_EXIT_CODE=%ERRORLEVEL%"
exit /b %MAVEN_EXIT_CODE%
