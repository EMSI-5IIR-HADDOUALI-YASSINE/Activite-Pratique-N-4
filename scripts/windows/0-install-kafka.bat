@echo off
REM Extrait kafka_2.13-3.9.1.tgz (dans Telechargements) vers C:\kafka avec le tar integre a Windows
set "TGZ=%USERPROFILE%\Downloads\kafka_2.13-3.9.1.tgz"
if not exist "%TGZ%" (
  echo Fichier introuvable : %TGZ%
  pause
  exit /b 1
)
if exist "C:\kafka\bin\windows" (
  echo Kafka est deja installe dans C:\kafka
  pause
  exit /b 0
)
echo Extraction en cours, patientez...
tar -xzf "%TGZ%" -C C:\
if errorlevel 1 (
  echo Echec de l'extraction.
  pause
  exit /b 1
)
ren "C:\kafka_2.13-3.9.1" kafka
if exist "C:\kafka\bin\windows" (
  echo OK : Kafka installe dans C:\kafka
) else (
  echo Probleme : C:\kafka\bin\windows introuvable
)
pause
