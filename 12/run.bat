@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"

if exist "C:\Program Files\Java\jdk-26.0.2.1\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.2.1"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

set "MAVEN=mvn"
if exist "..\.tools\apache-maven-3.9.11\bin\mvn.cmd" (
    set "MAVEN=..\.tools\apache-maven-3.9.11\bin\mvn.cmd"
)

echo Compile...
call "%MAVEN%" clean compile
if errorlevel 1 (
    echo Build failed. Check Java 26 and Maven.
    pause
    exit /b 1
)

echo.
java -Dfile.encoding=UTF-8 -cp target\classes var1.Main db.properties
if errorlevel 1 (
    echo Run failed.
    pause
    exit /b 1
)
echo.
pause
