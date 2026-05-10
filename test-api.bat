@echo off
chcp 65001 >nul
echo ========================================
echo Isekai API Test Script
echo ========================================
echo.

set BASE_URL=http://localhost:8080

echo [1/7] Health Check...
curl -s %BASE_URL%/api/health
echo.
echo.

echo [2/7] Get Game Snapshot...
curl -s %BASE_URL%/api/game/snapshot
echo.
echo.

echo [3/7] AI Chat - Query Party...
curl -s -X POST %BASE_URL%/api/game/chat ^
  -H "Content-Type: application/json" ^
  -d "{\"message\": \"Who is in my party?\"}"
echo.
echo.

echo [4/7] Start Level 1-1...
curl -s -X POST %BASE_URL%/api/game/act ^
  -H "Content-Type: application/json" ^
  -d "{\"actionType\": \"START_LEVEL\", \"payload\": {\"levelId\": \"1-1\"}}"
echo.
echo.

echo [5/7] AI Battle - First Attack...
curl -s -X POST %BASE_URL%/api/game/chat ^
  -H "Content-Type: application/json" ^
  -d "{\"message\": \"I want to attack the giant toad\"}"
echo.
echo.

echo [6/7] AI Battle - Second Attack...
curl -s -X POST %BASE_URL%/api/game/chat ^
  -H "Content-Type: application/json" ^
  -d "{\"message\": \"Attack again\"}"
echo.
echo.

echo [7/7] Check Battle Status...
curl -s -X POST %BASE_URL%/api/game/chat ^
  -H "Content-Type: application/json" ^
  -d "{\"message\": \"How much HP does the enemy have left?\"}"
echo.
echo.

echo ========================================
echo Test Complete!
echo ========================================
echo.
echo Tips:
echo - If you see JSON responses, the API is working
echo - Check IDE logs to confirm AI Tool calls
echo - Continue attacking until enemy HP is 0
echo.
pause
