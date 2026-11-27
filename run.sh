#!/bin/bash
# ==============================================================================
# Script Runner: Ensiklopedia Makhluk Hidup (Terminal CLI)
# ==============================================================================

# Pastikan eksekusi berjalan dari direktori script berada
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "================================================================="
echo "          RUNNER ENSIKLOPEDIA MAKHLUK HIDUP (TERMINAL)"
echo "================================================================="

# 1. Kompilasi source code Java
echo "[1/2] Mengompilasi kode sumber Java..."
find mahlukhidup -name "*.java" > sources.txt
javac @sources.txt
COMPILE_STATUS=$?
rm -f sources.txt

if [ $COMPILE_STATUS -ne 0 ]; then
    echo "[!] Kompilasi gagal. Silakan periksa pesan error di atas."
    exit 1
fi

echo "[2/2] Kompilasi berhasil!"
echo "================================================================="
echo "Menjalankan aplikasi..."
echo ""

# 2. Jalankan aplikasi (meneruskan seluruh argumen yang diberikan ke script)
java mahlukhidup.Main "$@"
