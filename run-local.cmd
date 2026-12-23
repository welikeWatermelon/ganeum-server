@echo off
rem Run the server for local development. Uses answers.local.csv, never the real answers.
rem Show Korean logs correctly
chcp 65001 >nul
cd /d "%~dp0"
if not exist data\out\vectors.f32 (
  echo data\out is empty. See data\README.md
  exit /b 1
)
set GANEUM_DATA_DIR=data/out
set GANEUM_ANSWERS_PATH=data/out/answers.local.csv
set GANEUM_LAUNCH_DATE=2026-12-23
set GANEUM_DB_PATH=build/local.db
call gradlew.bat bootRun --console=plain
