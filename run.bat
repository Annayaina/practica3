@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
set "JAVAC=javac"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" (
        set "JAVA=%JAVA_HOME%\bin\java.exe"
        set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    )
)
if not exist build\classes mkdir build\classes
(
    for %%f in (src\main\java\uvm\*.java) do @echo "src/main/java/uvm/%%~nxf"
    for %%f in (tests\uvm\*.java) do @echo "tests/uvm/%%~nxf"
) > build\sources.txt
"%JAVAC%" --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1
if "%~1"=="test" (
    "%JAVA%" -cp build\classes uvm.TestRunner
) else (
    "%JAVA%" -cp build\classes uvm.Main %*
)
exit /b %errorlevel%
