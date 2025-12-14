@echo off
echo ==============================================
echo   🚀 Auto GitHub Publisher (Clean Init Version)
echo ==============================================

:: Minta input dari user
set /p repo_url=Masukkan URL repository GitHub (contoh: https://github.com/username/myrepo.git) :
set /p commit_msg=Masukkan pesan commit (default: "Initial commit") :

if "%commit_msg%"=="" set commit_msg=Initial commit

echo.
echo 🧹 Mengecek apakah ada folder .git lama...

:: Hapus folder .git jika ada
if exist ".git" (
    echo 🗑️  Menghapus folder .git lama...
    rmdir /s /q .git
)

echo.
echo 🔧 Inisialisasi Git baru...
git init

echo.
echo 📦 Menambahkan semua file...
git add .

echo.
echo 🧾 Membuat commit...
git commit -m "%commit_msg%"

echo.
echo 🔗 Menyambungkan ke repository remote...
git remote remove origin >nul 2>&1
git remote add origin %repo_url%

echo.
echo 🚀 Push ke GitHub...
git branch -M main
git push -u origin main

echo.
echo ==============================================
echo ✅ Selesai! Repository baru berhasil di-publish.
echo ==============================================
pause
