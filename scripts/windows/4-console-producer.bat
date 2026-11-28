@echo off
title PRODUCER T1
call "%~dp0_env.bat"
cd /d C:\kafka
bin\windows\kafka-console-producer.bat --bootstrap-server localhost:9092 --topic T1
pause
