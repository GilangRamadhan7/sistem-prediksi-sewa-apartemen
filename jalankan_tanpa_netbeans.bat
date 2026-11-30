@echo off
rem Alternatif tanpa NetBeans (JDK 8). Jalankan setelah 2 JAR ada di folder lib
if not exist build\classes mkdir build\classes
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -source 1.8 -target 1.8 -cp "lib\*" -d build\classes @sources.txt && java -cp "build\classes;lib\*" main.Main
del sources.txt
pause
