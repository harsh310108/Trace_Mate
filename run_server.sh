#!/bin/bash

# Simple script to run our Java server
PROJECT_DIR="/Users/harsh/Java Project"
WEBAPP_DIR="$PROJECT_DIR/src/main/webapp"
LIB_DIR="$WEBAPP_DIR/WEB-INF/lib"
OUT_DIR="$PROJECT_DIR/out"

echo "=========================================="
echo " Starting the Super Simple Server..."
echo "=========================================="

echo "1. Cleaning up..."
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

echo "2. Compiling..."
cd "$PROJECT_DIR" || exit 1
find src/main/java -name "*.java" > sources.txt
javac -cp "$LIB_DIR/*" -d "$OUT_DIR" @sources.txt
if [ $? -eq 0 ]; then
    echo "   Success!"
else
    echo "   Failed to compile! Check Server.java"
    exit 1
fi

echo "3. Running..."
# Run the Server class
java -cp "$OUT_DIR:$LIB_DIR/*" Server
