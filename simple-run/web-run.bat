@echo off
setlocal
set JAVA_HOME=C:\Users\13043\.jdks\openjdk-25
set PATH=%JAVA_HOME%\bin;%PATH%
cd /d C:\Users\13043\Desktop\HealthProfessional-main\simple-run

echo [CLEAN] Removing old compiled classes...
if exist sources.txt del /f /q sources.txt
for /r %%f in (*.class) do del /f /q "%%f"

echo [BUILD] Compiling Java sources...
for /r %%f in (*.java) do @echo %%f >> sources.txt
javac -encoding UTF-8 -d . @sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo [START] Starting web server at http://localhost:8080
echo [LOGIN] Default credentials: admin / admin123
java com.health.app.web.WebServer
pause
endlocal
