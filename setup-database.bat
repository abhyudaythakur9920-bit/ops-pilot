@echo off
REM Creates the opspilot database. Asks for your MySQL root password.
mysql -u root -p -e "source sql/schema.sql"
if %ERRORLEVEL% EQU 0 (echo Database created.) else (echo Database setup FAILED.)
