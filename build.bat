@echo off
REM Compiles OpsPilot. Run this from inside the OpsPilot folder.
if not exist out mkdir out
javac --release 17 -cp "lib/*" -d out src\opspilot\*.java
if %ERRORLEVEL% EQU 0 (echo Build successful.) else (echo Build FAILED.)
