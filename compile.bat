@echo off
cd /d "%~dp0"
if not exist bin mkdir bin

set "JAVAC_EXE=javac"
if exist "C:\Program Files\Java\jdk-26.0.1\bin\javac.exe" (
    set "JAVAC_EXE=C:\Program Files\Java\jdk-26.0.1\bin\javac.exe"
)

echo Compiling ForgeLinkOOP (38 classes)...
"%JAVAC_EXE%" -d bin src\com\forgelink\exception\*.java src\com\forgelink\contract\*.java src\com\forgelink\model\*.java src\com\forgelink\service\*.java src\com\forgelink\util\*.java src\com\forgelink\app\*.java
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)
echo Compilation successful!
