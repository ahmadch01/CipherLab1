#!/bin/sh
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/*.java || { echo "Compile failed. Install a JDK 11 or newer."; exit 1; }
echo "Open http://localhost:9090"
java -cp out Main
