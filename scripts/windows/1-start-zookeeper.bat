@echo off
title ZOOKEEPER
set "LOG=%~dp0..\..\logs"
if not exist "%LOG%" mkdir "%LOG%"
call "%~dp0_env.bat"
cd /d C:\kafka
echo Zookeeper demarre (logs : logs\zookeeper.log) - NE PAS FERMER
call bin\windows\zookeeper-server-start.bat config\zookeeper.properties > "%LOG%\zookeeper.log" 2>&1
echo Zookeeper s'est arrete. Voir logs\zookeeper.log
pause
