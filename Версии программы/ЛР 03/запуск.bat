@echo off
cd /d "%~dp0"
if not exist out mkdir out
powershell -NoProfile -Command "$files = (Get-ChildItem src -Recurse -Filter *.java).FullName; javac -encoding UTF-8 -d out $files; exit $LASTEXITCODE"
if errorlevel 1 (pause & exit /b 1)
java -cp out view.DrawGUI
if errorlevel 1 pause
