@echo off
cd /d "%~dp0"
if not exist runtime mkdir runtime
javac --release 11 -encoding UTF-8 -cp "lib/*" -d runtime common\*.java server\*.java
if errorlevel 1 goto fail
java -cp "runtime;lib/*" Main %1
if errorlevel 1 goto fail
exit /b
:fail
echo Check JDK 11+, lib and port 18081.
pause
