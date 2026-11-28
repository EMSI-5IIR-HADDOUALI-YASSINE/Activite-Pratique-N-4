@echo off
title CONSUMER T1
call "%~dp0_env.bat"
cd /d C:\kafka
bin\windows\kafka-console-consumer.bat --bootstrap-server localhost:9092 --topic T1 --from-beginning
pause
