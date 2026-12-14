@echo off
rem Compiles and runs CyberBantay without Maven. Needs JDK 17 or newer.
cd /d "%~dp0"
if exist out rmdir /s /q out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    echo Compilation failed. Is JDK 17 or newer installed?
    pause
    exit /b 1
)
del sources.txt
java -cp out cyberbantay.Main
pause
