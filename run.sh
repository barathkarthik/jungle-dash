#!/bin/bash
# ============================================================
#  VOID DASH — Linux/macOS run script
# ============================================================
FX_LIB="libs/javafx-sdk/lib"
OUT_DIR="out"

if [ ! -f "$OUT_DIR/com/geometrydash/main/Main.class" ]; then
    echo " ERROR: Not compiled yet. Run ./compile.sh first."
    exit 1
fi

java --module-path "$FX_LIB" \
     --add-modules javafx.controls,javafx.graphics \
     -cp "$OUT_DIR" \
     com.geometrydash.main.Main
