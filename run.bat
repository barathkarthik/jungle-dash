@echo off
setlocal

REM ============================================================
REM  VOID DASH — Windows run script
REM ============================================================

set FX_LIB=libs\javafx-sdk\lib
set OUT_DIR=out

if not exist "%OUT_DIR%\com\geometrydash\main\Main.class" (
    echo  ERROR: Not compiled yet. Run compile.bat first.
    pause
    exit /b 1
)

java --module-path "%FX_LIB%" ^
     --add-modules javafx.controls,javafx.graphics ^
     -cp "%OUT_DIR%" ^
     com.geometrydash.main.Main
