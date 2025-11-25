@echo off
echo Compiling SimpleTextRenamerGUI...
javac -cp . src/SimpleTextRenamerGUI.java
if %ERRORLEVEL% == 0 (
    echo Compilation successful!
    echo Run the program with: simple_run.bat
) else (
    echo Compilation failed!
    pause
)