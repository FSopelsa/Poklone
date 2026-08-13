@echo off
setlocal

call "%~dp0mvn.cmd" -q test
if errorlevel 1 exit /b %ERRORLEVEL%

set "POKLONE_JAVA_EXE=java.exe"
if defined POKLONE_JAVA_HOME set "POKLONE_JAVA_EXE=%POKLONE_JAVA_HOME%\bin\java.exe"
if not defined POKLONE_JAVA_HOME if defined JAVA_HOME set "POKLONE_JAVA_EXE=%JAVA_HOME%\bin\java.exe"

"%POKLONE_JAVA_EXE%" -cp "%~dp0target\classes" se.poklone.Main %*
