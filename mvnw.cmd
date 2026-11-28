@echo off
rem Wrapper Maven minimal : telecharge Maven (distributionUrl) au premier lancement, puis l'execute.
setlocal
set "BASE=%~dp0"
set "PROPS=%BASE%.mvn\wrapper\maven-wrapper.properties"
set "DIST_URL="
for /f "usebackq tokens=1,* delims==" %%A in ("%PROPS%") do if "%%A"=="distributionUrl" set "DIST_URL=%%B"
if not defined DIST_URL (
  echo distributionUrl introuvable dans %PROPS%
  exit /b 1
)
set "ZIP_NAME=%DIST_URL%"
:strip
set "ZIP_NAME=%ZIP_NAME:*/=%"
if not "%ZIP_NAME:/=%"=="%ZIP_NAME%" goto strip
set "DIST_NAME=%ZIP_NAME:-bin.zip=%"
if defined MAVEN_USER_HOME (set "MUH=%MAVEN_USER_HOME%") else (set "MUH=%USERPROFILE%\.m2")
set "INSTALL_DIR=%MUH%\wrapper\dists\%DIST_NAME%"
set "MVN_CMD=%INSTALL_DIR%\%DIST_NAME%\bin\mvn.cmd"
if exist "%MVN_CMD%" goto run
echo Telechargement de Maven : %DIST_URL%
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $d='%INSTALL_DIR%'; New-Item -ItemType Directory -Force -Path $d | Out-Null; $z=Join-Path $d 'maven.zip'; Invoke-WebRequest -UseBasicParsing -Uri '%DIST_URL%' -OutFile $z; Add-Type -AssemblyName System.IO.Compression.FileSystem; [IO.Compression.ZipFile]::ExtractToDirectory($z,$d); Remove-Item $z"
if errorlevel 1 exit /b 1
:run
"%MVN_CMD%" %*
exit /b %ERRORLEVEL%
