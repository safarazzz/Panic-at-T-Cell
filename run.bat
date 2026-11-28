@echo off
echo ========================================================
echo  Menjalankan Game: Panic at T-Cell!
echo ========================================================

java -cp "bin;lib/*;." Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Pastikan program sudah di-compile terlebih dahulu dengan menjalankan compile.bat
    pause
)
