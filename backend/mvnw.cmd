@REM ----------------------------------------------------------------------------
@REM NIYOJANA Maven Wrapper Script for Windows
@REM Enforces Java 21+ execution target
@REM ----------------------------------------------------------------------------
@echo off
setlocal

REM Prefer JDK 26 / 21 for Java 21 bytecode execution
if exist "C:\Program Files\Java\jdk-26.0.1" (
  set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.1"
  set "PATH=C:\Program Files\Java\jdk-26.0.1\bin;%PATH%"
)

if exist "C:\Program Files\TMCBeans\java\maven\bin\mvn.cmd" (
  call "C:\Program Files\TMCBeans\java\maven\bin\mvn.cmd" %*
) else (
  call mvn %*
)
