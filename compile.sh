#!/bin/bash
echo "============================================"
echo "  CampusConnect - Compiling Project"
echo "============================================"

mkdir -p out

echo "[1/2] Compiling Java source files..."
javac -cp "lib/*" -d out -sourcepath src src/server/RMIServer.java src/bridge/HttpBridgeServer.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    exit 1
fi

echo "[2/2] Compilation successful!"
echo ""
echo "Next steps:"
echo "  1. Run: ./run-server.sh  (Start RMI Server)"
echo "  2. Run: ./run-client.sh  (Start HTTP Bridge)"
echo "  3. Open: http://localhost:8080"
