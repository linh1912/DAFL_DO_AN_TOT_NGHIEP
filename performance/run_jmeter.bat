@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0.."
echo ============================================
echo   DAFL - Chay kiem thu hieu nang JMeter
echo   Backend phai dang chay: docker compose up -d
echo ============================================
if defined JMETER_HOME if exist "%JMETER_HOME%\bin\jmeter.bat" set "JMETER_BIN=%JMETER_HOME%\bin\jmeter.bat"
if not defined JMETER_BIN (
  where jmeter >nul 2>&1
  if not errorlevel 1 set "JMETER_BIN=jmeter"
)
if not defined JMETER_BIN (
  echo [LOI] Khong tim thay JMeter tren may.
  echo Cai JMeter 5.6 roi giai nen, sau do chay lenh:
  echo   setx JMETER_HOME "C:\apache-jmeter-5.6.3"
  echo Tai tai: https://jmeter.apache.org/download_jmeter.cgi
  pause
  exit /b 1
)
set THREADS=%~1
if "%THREADS%"=="" set THREADS=20
set DURATION=%~2
if "%DURATION%"=="" set DURATION=600
for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd-HHmmss"') do set TS=%%i
set OUTDIR=performance\results\%TS%
if not exist "%OUTDIR%" mkdir "%OUTDIR%"
echo [1/2] Dang chay JMeter: %THREADS% user, ramp-up 60s, %DURATION% giay (10 phut)...
call "%JMETER_BIN%" -n -t performance\dafl-loadtest-cart-fixed-v2.jmx -Jthreads=%THREADS% -Jduration=%DURATION% -Jrampup=60 -Jtarget_host=localhost -Jtarget_port=5000 -l "%OUTDIR%\results.jtl" -e -o "%OUTDIR%\report"
if not exist "%OUTDIR%\report\index.html" (
  echo [LOI] Chay JMeter that bai. Kiem tra log o tren.
  pause
  exit /b 1
)
echo [2/2] Bao cao HTML:
echo   %~dp0%OUTDIR%\report\index.html
echo Quality Gate: loi nho hon hoac bang 2%%, thoi gian phan hoi trung binh nho hon hoac bang 1000ms
start "" "%OUTDIR%\report\index.html"
pause
exit /b 0
