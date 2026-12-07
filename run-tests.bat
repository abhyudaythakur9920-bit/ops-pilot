@echo off
REM Runs the 20 logic checks. Run build.bat first.
javac -cp out -d out test\SelfTest.java
java -cp out SelfTest
