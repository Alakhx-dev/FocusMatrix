@echo off
title FocusMatrix Java Web & Servlet Server
echo ====================================================================
echo    FOCUSMATRIX: TIME MANAGEMENT & TASK PRIORITIZATION SYSTEM
echo             Galgotias University SCSE - Review 2
echo ====================================================================
echo.
echo Starting FocusMatrix Servlet Container on http://localhost:8080 ...
java -cp "lib\mysql-connector-j-8.4.0.jar;lib\servlet-api.jar;bin" com.focusmatrix.Main
pause
