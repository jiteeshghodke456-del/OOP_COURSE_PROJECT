#!/bin/sh
# Compile every .java file into the "out" folder, then run the program.
#   ./run.sh        -> interactive menu
#   ./run.sh demo   -> plays every case automatically
rm -rf out
javac -d out $(find src -name "*.java") && java -cp out bank.Main "$@"
