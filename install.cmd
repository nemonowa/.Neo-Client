@echo off
rem .Neo-Client installer for Windows: copies .Neo-Client.json into .minecraft\versions\.Neo-Client
rem Finds the JSON in "<this folder>\.Neo-Client\" (release zip) or next to this script
rem (repository checkout, or the zip extracted straight into versions\.Neo-Client).
rem Usage: install.cmd [path-to-.minecraft]
rem Default: %APPDATA%\.minecraft, or the Microsoft Store launcher's .minecraft when that one is missing.
setlocal
set "MC=%~1"
set "STORE_MC=%LOCALAPPDATA%\Packages\Microsoft.4297127D64EC6_8wekyb3d8bbwe\LocalCache\Roaming\.minecraft"
if not defined MC set "MC=%APPDATA%\.minecraft"
if "%~1"=="" if not exist "%MC%\" if exist "%STORE_MC%\" set "MC=%STORE_MC%"
set "DEST=%MC%\versions\.Neo-Client"
set "HERE=%~dp0"
if not exist "%MC%\" (echo .minecraft not found: %MC% ^(pass it as the first argument^)& goto fail)
set "SRC="
if exist "%HERE%.Neo-Client\.Neo-Client.json" set "SRC=%HERE%.Neo-Client\.Neo-Client.json"
if not defined SRC if exist "%HERE%.Neo-Client.json" set "SRC=%HERE%.Neo-Client.json"
if not defined SRC (echo missing: %HERE%.Neo-Client\.Neo-Client.json& goto fail)
tasklist /fi "imagename eq MinecraftLauncher.exe" 2>nul | find /i "MinecraftLauncher.exe" >nul && (echo Minecraft Launcher is running. Close it completely and run again.& goto fail)
if not exist "%DEST%\" mkdir "%DEST%" || goto fail
rem When this script already sits in versions\.Neo-Client, the JSON is in place: nothing to copy
for %%A in ("%SRC%") do for %%B in ("%DEST%\.Neo-Client.json") do if /i "%%~fA"=="%%~fB" goto ok
copy /y "%SRC%" "%DEST%\.Neo-Client.json" >nul || goto fail
:ok
if not exist "%DEST%\.Neo-Client.json" goto fail
echo OK: %DEST%\.Neo-Client.json
pause
exit /b 0
:fail
echo INSTALL FAILED
pause
exit /b 1
