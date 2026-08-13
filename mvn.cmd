@echo off
setlocal

if defined POKLONE_JAVA_HOME (
    if not exist "%POKLONE_JAVA_HOME%\bin\java.exe" (
        echo POKLONE_JAVA_HOME does not contain a JDK: "%POKLONE_JAVA_HOME%". 1>&2
        exit /b 1
    )
    set "JAVA_HOME=%POKLONE_JAVA_HOME%"
    set "PATH=%POKLONE_JAVA_HOME%\bin;%PATH%"
) else if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" (
        echo JAVA_HOME does not contain a JDK: "%JAVA_HOME%". 1>&2
        exit /b 1
    )
) else (
    where java.exe >nul 2>nul
    if errorlevel 1 (
        echo Poklone requires JDK 21 or newer on JAVA_HOME or PATH. 1>&2
        echo You can also set POKLONE_JAVA_HOME to an installed JDK. 1>&2
        exit /b 1
    )
)

if not defined MAVEN_USER_HOME (
    set "MAVEN_USER_HOME=%~dp0.m2"
)

call "%~dp0mvnw.cmd" %*
set "MVN_EXIT_CODE=%ERRORLEVEL%"

endlocal & exit /b %MVN_EXIT_CODE%
