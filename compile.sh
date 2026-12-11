#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if ! command -v javac >/dev/null 2>&1; then
    echo "[ERROR] javac tidak ditemukan. Pastikan JDK sudah terinstal dan ada di PATH." >&2
    exit 1
fi

echo "=== Menyiapkan folder compile ==="
rm -rf compile
mkdir -p compile

echo "=== Mengcompile kode Java ke folder compile ==="
SOURCES_FILE="$(mktemp)"
trap 'rm -f "$SOURCES_FILE"' EXIT

find mahlukhidup -type f -name "*.java" > "$SOURCES_FILE"

if [ ! -s "$SOURCES_FILE" ]; then
    echo "[ERROR] Tidak ada file .java ditemukan di folder mahlukhidup." >&2
    exit 1
fi

javac -encoding UTF-8 -d compile @"$SOURCES_FILE"

if [ -d "mahlukhidup/gui/assets" ]; then
    echo "=== Menyalin aset GUI ke folder compile ==="
    mkdir -p compile/mahlukhidup/gui/assets
    cp -r mahlukhidup/gui/assets/. compile/mahlukhidup/gui/assets/
fi

echo ""
echo "[SUKSES] Kompilasi selesai! Hasil berada di folder 'compile'."
echo ""
echo "Cara menjalankan:"
echo "  GUI : java -cp compile mahlukhidup.gui.MainGUI"
echo "  CLI : java -cp compile mahlukhidup.Main"
