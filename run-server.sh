#!/bin/bash
echo "Starting CampusConnect RMI Server..."
java -cp "out:lib/*" server.RMIServer
