@echo off
setlocal
cd /d "%~dp0"

set "JAVAC="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
if not defined JAVAC (
    for /f "delims=" %%J in ('where javac 2^>nul') do if not defined JAVAC set "JAVAC=%%J"
)
if not defined JAVAC (
    for /d %%J in ("%ProgramFiles%\Java\jdk*") do if not defined JAVAC if exist "%%~fJ\bin\javac.exe" set "JAVAC=%%~fJ\bin\javac.exe"
)
if not defined JAVAC (
    echo A JDK 8 or newer is required. Install a JDK, then set JAVA_HOME or add its bin folder to PATH.
    goto :error
)

for %%J in ("%JAVAC%") do set "JAVA=%%~dpJjava.exe"
if not exist "%JAVA%" (
    echo Could not find java.exe beside the selected javac.exe: "%JAVAC%"
    goto :error
)

if not exist build mkdir build
"%JAVAC%" -source 8 -target 8 -sourcepath src\main\java -d build src\main\java\parkour\Main.java
if errorlevel 1 (
    echo Game compilation failed.
    goto :error
)
if exist images (
    xcopy /E /I /Y images build\images\ >nul
    if errorlevel 1 (
        echo Could not copy the game assets into the build folder.
        goto :error
    )
)
if exist src\main\resources (
    xcopy /E /I /Y src\main\resources build\ >nul
    if errorlevel 1 (
        echo Could not copy the game resources into the build folder.
        goto :error
    )
)

"%JAVA%" -cp build parkour.Main
if errorlevel 1 (
    echo The game closed with an error.
    goto :error
)
exit /b 0

:error
echo.
pause
exit /b 1
