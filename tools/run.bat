@echo off
:: clean old binaries
rmdir /s /q bin
mkdir bin

:: compile source files and include libraries
javac -d "bin/classes" -cp "lib/*" src/main/java/com/example/App.java

:: run the application if compilation succeeded
if %errorlevel% equ 0 (
    echo --- Running Application ---
    java -cp "bin/classes;lib/*" com.example.App
) else (
    echo Compilation failed.
)
pause
