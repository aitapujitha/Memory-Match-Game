
@echo off

set FX=C:\Users\siva pujitha\Downloads\openjfx-27.0.1.1_windows-x64_bin-sdk\javafx-sdk-27.0.1.1\lib

echo Compiling Memory Match Game...

javac --module-path "%FX%" --add-modules javafx.controls MemoryGameFX.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b
)

echo Starting Memory Match Game...

java --module-path "%FX%" --add-modules javafx.controls MemoryGameFX

pause
