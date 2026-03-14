#!/bin/bash
# ============================================================
#  VOID DASH — Linux/macOS compile script
# ============================================================
set -e

FX_LIB="libs/javafx-sdk/lib"
SRC_DIR="src"
OUT_DIR="out"

if [ ! -f "$FX_LIB/javafx.graphics.jar" ]; then
    echo ""
    echo " ERROR: JavaFX SDK not found at $FX_LIB"
    echo " Download from: https://gluonhq.com/products/javafx/"
    echo " Extract so that libs/javafx-sdk/lib/ contains the .jar files"
    echo ""
    exit 1
fi

mkdir -p "$OUT_DIR"

echo "Compiling VOID DASH..."

find "$SRC_DIR" -name "*.java" > sources.txt
echo "module-info.java" >> sources.txt

javac --module-path "$FX_LIB" \
      --add-modules javafx.controls,javafx.graphics \
      -d "$OUT_DIR" \
      @sources.txt

rm sources.txt

echo ""
echo " Compilation successful!  Run:  ./run.sh"
echo ""
