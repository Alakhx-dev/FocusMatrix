@echo off
title FocusMatrix Automated Test Runner
echo ====================================================================
echo    FOCUSMATRIX AUTOMATED TEST SUITE (REVIEW 2)
echo ====================================================================
java -cp "lib\mysql-connector-j-8.4.0.jar;lib\servlet-api.jar;bin" com.focusmatrix.FocusMatrixTestSuite
pause
