@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
	echo Java was not found. Install Java 25 or newer to compile ExtraAbilities.
	echo Minecraft itself runs this mod on Java 21.
	exit /b 1
)

java -version 2>&1 | findstr /C:"version \"25" /C:"version \"26" /C:"version \"27" /C:"version \"28" /C:"version \"29" /C:"version \"3" >nul
if errorlevel 1 (
	echo ExtraAbilities needs Java 25 or newer to compile.
	echo Minecraft itself runs this mod on Java 21.
	java -version
	exit /b 1
)

call gradlew.bat build --no-daemon
if errorlevel 1 exit /b 1

if not exist "dist\ExtraAbilities.jar" (
	echo The build finished without dist\ExtraAbilities.jar
	exit /b 1
)

echo Built dist\ExtraAbilities.jar
exit /b 0
