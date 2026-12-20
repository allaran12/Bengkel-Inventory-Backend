@echo off
setlocal
if not defined APP_PROFILE set "APP_PROFILE=prod"
pushd "%~dp0"
if errorlevel 1 exit /b 1
java -Duser.timezone=Asia/Jakarta -jar "Bengkel-Backend.jar" %*
set "RUN_RESULT=%ERRORLEVEL%"
popd
exit /b %RUN_RESULT%
