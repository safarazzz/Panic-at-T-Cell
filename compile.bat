@echo off
echo ========================================================
echo  Kompilasi Program TMD DPBO - Panic at T-Cell!
echo ========================================================

if not exist bin mkdir bin

echo Mengompilasi seluruh kode program Java (MVP)...
javac -encoding UTF-8 -d bin -cp "lib/*;src" src/model/*.java src/view/*.java src/presenter/*.java src/*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================================
    echo  [SUKSES] Kompilasi Berhasil Tanpa Error!
    echo ========================================================
) else (
    echo.
    echo  [GAGAL] Kompilasi menemukan error, periksa pesan di atas.
)
pause
