@echo off
rem Kompileerib rakenduse ja testid ning kaivitab koik JUnit testid uhe kasuga.
chcp 65001 >nul
set CP=lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar
if exist out-test rmdir /s /q out-test
mkdir out-test
javac -encoding UTF-8 -cp %CP% -d out-test src\*.java test\*.java || exit /b 1
setlocal enabledelayedexpansion
set CLASSES=
for %%f in (test\*Test.java) do set CLASSES=!CLASSES! %%~nf
java -Dfile.encoding=UTF-8 -cp out-test;%CP% org.junit.runner.JUnitCore %CLASSES%
