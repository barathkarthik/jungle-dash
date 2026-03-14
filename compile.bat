@echo off
setlocal

REM ============================================================
REM  VOID DASH — Windows compile script
REM ============================================================
REM
REM  BEFORE RUNNING:
REM  1. Download JavaFX SDK for Windows from https://gluonhq.com/products/javafx/
REM  2. Extract it so that libs\javafx-sdk\lib\ contains the .jar files
REM  3. Run this script from the project root:   compile.bat
REM
REM ============================================================

set FX_LIB=libs\javafx-sdk\lib
set SRC_DIR=src
set OUT_DIR=out

REM Check JavaFX SDK exists
if not exist "%FX_LIB%\javafx.graphics.jar" (
    echo.
    echo  ERROR: JavaFX SDK not found at %FX_LIB%
    echo  Please download JavaFX SDK and extract it to libs\javafx-sdk\
    echo  Download: https://gluonhq.com/products/javafx/
    echo.
    pause
    exit /b 1
)

REM Create output directory
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

echo Compiling VOID DASH...

REM Gather all .java files
for /r "%SRC_DIR%" %%f in (*.java) do echo %%f >> sources.txt
echo module-info.java >> sources.txt

REM Compile
javac --module-path "%FX_LIB%" ^
      --add-modules javafx.controls,javafx.graphics ^
      -d "%OUT_DIR%" ^
      @sources.txt

del sources.txt

if %ERRORLEVEL% == 0 (
    echo.
    echo  Compilation successful! Run:  run.bat
    echo.
) else (
    echo.
    echo  Compilation FAILED. Check errors above.
    echo.
    pause
)
