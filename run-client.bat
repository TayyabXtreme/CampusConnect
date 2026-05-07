@echo off
echo ============================================
echo   CampusConnect - Starting HTTP Bridge
echo ============================================
echo.
echo Make sure RMI Server is running first!
echo.
java -cp "out;lib/*" bridge.HttpBridgeServer
pause
