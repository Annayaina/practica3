@echo off
setlocal
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
(for %%f in (src\main\java\uvm\*.java tests\uvm\*.java) do @echo "%%f") > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1
if "%~1"=="test" (
    java -cp build\classes uvm.TestRunner
) else (
    java -cp build\classes uvm.Main %*
)
exit /b %errorlevel%
