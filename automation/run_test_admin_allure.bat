@echo off
chcp 65001 > nul
echo ========================================================
echo   DAFL AUTOMATION - DO AN CONTINUOUS TESTING
echo   Che do: Chay test ADMIN (testng-admin.xml) + tao bao cao Allure
echo   Target SUT: http://localhost:3001 - 18 lop admin, 305 test
echo   Bao cao HTML: bao-cao\allure-admin-YYYYMMDD-HHMMSS\index.html
echo ========================================================
cd /d "%~dp0"

rem ===== Buoc 0: Kiem tra SUT admin :3001 co dang chay khong =====
set HTTP_CODE=
for /f %%i in ('curl -s -o nul -w "%%{http_code}" http://localhost:3001 2^>nul') do set HTTP_CODE=%%i
if not "%HTTP_CODE%"=="200" (
    echo [LOI] Admin :3001 khong tra ve 200 - ma hien tai: %HTTP_CODE%.
    echo Hay chay Docker truoc:  cd C:\Users\Acer\DAFL ^&^& docker compose up -d
    echo Sau do chay lai file nay.
    pause
    exit /b 1
)
echo [OK] Admin :3001 dang chay (HTTP 200).

rem ===== Buoc 1: Chay test admin (dung lai script cu, co san JAVA_HOME + Maven Wrapper) =====
rem ===== Xoa ket qua Allure cu de bao cao chi co lan chay nay =====
if exist "target\allure-results" rmdir /s /q "target\allure-results"

echo [1/2] Dang chay 305 test admin (Chrome co giao dien)...
call "%~dp0run_test_admin.bat"

rem ===== Buoc 2: Tao bao cao Allure HTML tu ket qua test =====
if not exist "target\allure-results" (
    echo [LOI] Khong tim thay target\allure-results - test chua chay hoac chua sinh ket qua.
    pause
    exit /b 1
)
echo [2/2] Dang tao bao cao Allure...
call "%~dp0mvnw.cmd" allure:report
if not exist "target\site\allure-maven-plugin\index.html" (
    echo [LOI] Tao bao cao that bai. Kiem tra lai log Maven o tren.
    pause
    exit /b 1
)
for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd-HHmmss"') do set TS=%%i
xcopy /e /i /q "target\site\allure-maven-plugin" "..\bao-cao\allure-admin-%TS%"
xcopy /e /i /q "target\allure-results" "..\bao-cao\allure-results-admin-%TS%"
echo [OK] Bao cao Allure da tao xong:
echo      %~dp0..\bao-cao\allure-admin-%TS%\index.html
echo [OK] Dang mo bao cao qua may chu local - xem xong bam Ctrl + C de dung.
call "%~dp0mvnw.cmd" allure:serve
pause
exit /b 0
