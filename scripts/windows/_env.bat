@echo off
REM Trouve un JDK si java n'est pas dans le PATH (prefere 21 / 17)
where java >nul 2>&1
if not errorlevel 1 goto :eof
for %%V in (21 17 23 22 24 25) do (
  for /d %%D in ("%USERPROFILE%\.jdks\*%%V*" "C:\Program Files\Java\jdk-%%V*" "C:\Program Files\Eclipse Adoptium\jdk-%%V*" "C:\Program Files\Microsoft\jdk-%%V*") do (
    if exist "%%~D\bin\java.exe" (
      set "JAVA_HOME=%%~D"
      set "PATH=%%~D\bin;%PATH%"
      goto :eof
    )
  )
)
