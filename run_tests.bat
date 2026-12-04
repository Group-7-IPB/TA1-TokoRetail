@echo off
REM ==== Menjalankan semua test case (input dari folder test\) ====
REM Hasil output disimpan ke folder hasil-test\
cd /d "%~dp0"
if not exist out mkdir out
if not exist hasil-test mkdir hasil-test
javac -d out src\*.java
if errorlevel 1 (
    echo Kompilasi gagal.
    pause
    exit /b 1
)
for %%f in (test\TC*.txt) do (
    echo Menjalankan %%~nf ...
    java -cp out Main < "%%f" > "hasil-test\output_%%~nf.txt"
)
echo Selesai. Lihat folder hasil-test\
pause
