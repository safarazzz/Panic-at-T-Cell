@echo off
echo compiling Panic at T-Cell..
echo.

if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -cp "lib/*;src" src/model/*.java src/view/*.java src/presenter/*.java src/*.java

if %ERRORLEVEL% EQU 0 (
    echo program has been compiled!
) else (
    echo compile error!
)
