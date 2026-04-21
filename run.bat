@echo off
set JAR="C:\Program Files\Java\jdk-21\bin\jar.exe"

cd src

echo Compiling...
javac -cp "../lib/mysql-connector-j-9.6.0.jar;../lib/json-20251224.jar" util/DBConnect.java api/TMDBClient.java gui/MainFrame.java gui/MovieListPanel.java gui/MovieDetailPanel.java gui/AdminPanel.java gui/SeatPickerPanel.java gui/BookingConfirmPanel.java Main.java

if %errorlevel% neq 0 (
    echo Compile failed.
    pause
    exit /b
)

echo Compile successful.

echo Building jar...
if exist ..\jar_temp rmdir /s /q ..\jar_temp
mkdir ..\jar_temp

:: Copy ALL files and subfolders from src into jar_temp
xcopy /s /e /q . ..\jar_temp\

:: Remove java source files from temp - we only want class files
cd ..\jar_temp
del /s /q *.java

:: Extract dependency jars into temp folder
%JAR% xf ..\lib\mysql-connector-j-9.6.0.jar
%JAR% xf ..\lib\json-20251224.jar

:: Create manifest
echo Main-Class: Main > manifest.txt

:: Build the jar
%JAR% cfm ..\CinemaBookingSystem.jar manifest.txt .

:: Clean up
cd ..
rmdir /s /q jar_temp

echo.
echo Done - CinemaBookingSystem.jar created in gfg folder
echo Run with: java -jar CinemaBookingSystem.jar
pause