@echo off
title FocusMatrix Java Desktop GUI
echo ====================================================================
echo    FOCUSMATRIX: JAVA SWING DESKTOP GUI & MULTITHREADED TIMER
echo             Galgotias University SCSE - Review 2
echo ====================================================================
echo.
echo Launching FocusMatrix Java Swing Desktop GUI Client...
java -cp "lib\mysql-connector-j-8.4.0.jar;lib\servlet-api.jar;bin" com.focusmatrix.gui.FocusMatrixGUI
pause
