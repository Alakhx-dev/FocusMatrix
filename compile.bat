@echo off
title Compile FocusMatrix Java Backend, Servlets, GUI & Tests
echo Compiling FocusMatrix source modules...
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.4.0.jar;lib\servlet-api.jar;src" -d bin src\com\focusmatrix\Main.java src\com\focusmatrix\model\*.java src\com\focusmatrix\exception\*.java src\com\focusmatrix\engine\*.java src\com\focusmatrix\database\*.java src\com\focusmatrix\concurrency\*.java src\com\focusmatrix\gui\*.java src\com\focusmatrix\servlet\*.java src\com\focusmatrix\web\*.java test\com\focusmatrix\*.java
if %errorlevel% equ 0 (
    echo [SUCCESS] All Java classes, Servlets, GUI, and Tests compiled cleanly to bin\ !
) else (
    echo [ERROR] Compilation failed.
)
pause
