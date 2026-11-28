@echo off
title KAFKA SERVER
set "LOG=%~dp0..\..\logs"
if not exist "%LOG%" mkdir "%LOG%"
call "%~dp0_env.bat"
REM evite l'appel a wmic (supprime de Windows 11) dans kafka-server-start.bat
set "KAFKA_HEAP_OPTS=-Xmx1G -Xms1G"
set "KAFKA_LOG4J_OPTS=-Dlog4j.configuration=file:C:/kafka/config/log4j.properties"
cd /d C:\kafka
echo Kafka demarre (logs : logs\kafka.log) - NE PAS FERMER
call bin\windows\kafka-run-class.bat kafka.Kafka config\server.properties > "%LOG%\kafka.log" 2>&1
echo EXIT CODE %ERRORLEVEL% >> "%LOG%\kafka.log"
echo Kafka s'est arrete. Voir logs\kafka.log
pause
