@echo off
cd /d "%~dp0"
"C:\Program Files\nodejs\npm.cmd" run dev -- --host 127.0.0.1 1>"frontend-run.log" 2>"frontend-run.err.log"
