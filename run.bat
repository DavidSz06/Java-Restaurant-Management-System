@echo off
rem Starts the Restaurant Management System with the "java" on the PATH (Java 17 or newer is needed).
cd /d "%~dp0"
set JAR=restaurant-management-system.jar
if not exist "%JAR%" set JAR=target\restaurant-management-system.jar
if not exist "%JAR%" (
    echo restaurant-management-system.jar was not found next to run.bat.
    echo If you opened run.bat inside the zip, extract the zip first ^(Extract all^), then run it again.
    pause
    exit /b 1
)
java -jar "%JAR%"
if errorlevel 1 (
    echo.
    echo The program could not start. It needs Java 17 or newer: check it with  java -version
    pause
)
