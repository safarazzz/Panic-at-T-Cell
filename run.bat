@echo off
if not exist "bin\Main.class" (
    echo run the compile.bat first!
    exit /b 1
)

echo running Panic at T-Cell..
java -cp "bin;lib/*;." Main

if %ERRORLEVEL% NEQ 0 (
    echo run the compile.bat first!
)
