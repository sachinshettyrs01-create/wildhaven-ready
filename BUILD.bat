@echo off
cd /d "%~dp0"
java -version 2>&1 | findstr /R /C:"version.*21" >nul || (echo Install Java 21 first, then run this again. & pause & exit /b)
call gradlew.bat build
if errorlevel 1 (echo BUILD FAILED - send a screenshot of the red error. & pause & exit /b)
echo DONE - your mod is in the build\libs folder.
explorer build\libs
pause
