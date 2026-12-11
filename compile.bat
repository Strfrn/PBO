@echo off
setlocal

cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] javac tidak ditemukan. Pastikan JDK sudah terinstal dan ditambahkan ke PATH.
    exit /b 1
)

echo === Menyiapkan folder compile ===
if not exist "compile" (
    mkdir "compile"
) else (
    rmdir /s /q "compile"
    mkdir "compile"
)

echo === Mengumpulkan file sumber Java ===
set "SOURCES_FILE=%TEMP%\pbo_sources_%RANDOM%.txt"
dir /s /b "mahlukhidup\*.java" > "%SOURCES_FILE%"

if not exist "%SOURCES_FILE%" (
    echo [ERROR] Gagal membuat daftar file sumber.
    exit /b 1
)

echo === Mengcompile kode Java ke folder compile ===
javac -encoding UTF-8 -d "compile" @"%SOURCES_FILE%"
set "COMPILE_ERR=%errorlevel%"
del /q "%SOURCES_FILE%" >nul 2>nul

if not "%COMPILE_ERR%"=="0" (
    echo [ERROR] Kompilasi gagal dengan kode error %COMPILE_ERR%.
    exit /b %COMPILE_ERR%
)

if exist "mahlukhidup\gui\assets" (
    echo === Menyalin aset GUI ke folder compile ===
    xcopy /e /i /q /y "mahlukhidup\gui\assets" "compile\mahlukhidup\gui\assets" >nul
)

echo.
echo [SUKSES] Kompilasi selesai! Hasil berada di folder "compile".
echo.
echo Cara menjalankan:
echo   GUI : java -cp compile mahlukhidup.gui.MainGUI
echo   CLI : java -cp compile mahlukhidup.Main
echo.
endlocal
