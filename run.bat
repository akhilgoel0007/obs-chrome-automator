@echo off

title OBS Automator

echo Starting OBS Automator...
echo.

chcp 65001 > nul

java -Dfile.encoding=UTF-8 -jar ./target/automator-1.0.jar

pause