@echo off
rem Compile every .java file into the "out" folder, then run the program.
rem   run.bat        -> interactive menu
rem   run.bat demo   -> plays every case automatically
cd /d "%~dp0"
if exist out rmdir /s /q out
javac -d out src\bank\*.java src\bank\model\*.java src\bank\interfaces\*.java src\bank\service\*.java src\bank\exceptions\*.java src\bank\util\*.java
if errorlevel 1 exit /b 1
java -cp out bank.Main %1
