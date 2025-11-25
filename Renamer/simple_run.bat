@echo off
echo Running SimpleTextRenamerGUI...
java -cp . src.SimpleTextRenamerGUI
if %ERRORLEVEL% NEQ 0 (
    echo Failed to run the program!
    pause
)