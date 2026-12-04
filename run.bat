@echo off
REM ==== Compile & jalankan Sistem Manajemen Toko Retail ====
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
    echo Kompilasi gagal. Pastikan JDK sudah terpasang dan javac ada di PATH.
    pause
    exit /b 1
)
java -cp out Main
pause
