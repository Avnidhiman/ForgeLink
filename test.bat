@echo off
cd /d "%~dp0"
call compile.bat
if errorlevel 1 pause & exit /b 1

set "JAVA_EXE=java"
if exist "C:\Program Files\Java\jdk-26.0.1\bin\java.exe" (
    set "JAVA_EXE=C:\Program Files\Java\jdk-26.0.1\bin\java.exe"
)

"%JAVA_EXE%" -cp bin com.forgelink.util.ForgeLinkTestSuite
pause
