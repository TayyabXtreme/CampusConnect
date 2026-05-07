@echo off
echo ============================================
echo   CampusConnect - Compiling Project
echo ============================================
echo.

if not exist out mkdir out

echo [1/2] Compiling Java source files...
javac -cp "lib/*" -d out -sourcepath src src/server/RMIServer.java src/bridge/HttpBridgeServer.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [2/2] Compilation successful!
echo.
echo ============================================
echo   Build complete! Output in /out directory
echo ============================================
echo.
echo Next steps:
echo   1. Run: run-server.bat  (Start RMI Server)
echo   2. Run: run-client.bat  (Start HTTP Bridge)
echo   3. Open: http://localhost:8080
echo.
pause
