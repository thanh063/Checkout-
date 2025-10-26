@echo off
REM === Chạy GUI trực tiếp, classpath + db.path rõ ràng ===
cd /d "%~dp0"

set "CP=..\out;sqlite-jdbc-3.45.2.0.jar;slf4j-api-2.0.13.jar;slf4j-simple-2.0.13.jar"
set "DB=%~dp0..\Database\shop.db"

if not exist "..\out" echo [ERR] Khong co folder ..\out & pause & exit /b 1
if not exist "sqlite-jdbc-3.45.2.0.jar" echo [ERR] Thieu sqlite-jdbc-3.45.2.0.jar & pause & exit /b 1
if not exist "slf4j-api-2.0.13.jar"    echo [ERR] Thieu slf4j-api-2.0.13.jar & pause & exit /b 1
if not exist "slf4j-simple-2.0.13.jar" echo [ERR] Thieu slf4j-simple-2.0.13.jar & pause & exit /b 1

echo CP=%CP%
echo DB=%DB%
where java
java -version

java -cp "%CP%" -Ddb.path="%DB%" com.shop.app.GuiMain
echo.
pause
