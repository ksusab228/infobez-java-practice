@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)
"%JAVAC%" -encoding UTF-8 -d out src\ru\edu\pr01\OrderCalculator.java
if errorlevel 1 exit /b 1
"%JAVA%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out ru.edu.pr01.OrderCalculator
exit /b %errorlevel%
