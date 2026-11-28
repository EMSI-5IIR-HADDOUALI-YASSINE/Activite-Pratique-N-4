@echo off
set "LOG=%~dp0..\..\logs"
if not exist "%LOG%" mkdir "%LOG%"
(
echo === PATH java ===
where java
echo === .jdks ===
dir /b "%USERPROFILE%\.jdks"
echo === Program Files Java ===
dir /b "C:\Program Files\Java" "C:\Program Files\Eclipse Adoptium" "C:\Program Files\Microsoft"
call "%~dp0_env.bat"
echo === apres _env : JAVA_HOME=%JAVA_HOME% ===
java -version
echo === C:\kafka ===
dir /b C:\kafka C:\kafka\bin\windows
) > "%LOG%\diag.log" 2>&1
