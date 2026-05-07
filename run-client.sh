#!/bin/bash
echo "Starting CampusConnect HTTP Bridge..."
echo "Make sure RMI Server is running first!"
java -cp "out:lib/*" bridge.HttpBridgeServer
