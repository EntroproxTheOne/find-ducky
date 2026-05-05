@echo off
setlocal
set "GRADLE_BAT=%USERPROFILE%\.gradle\wrapper\dists\gradle-8.14-bin\38aieal9i53h9rfe7vjup95b9\gradle-8.14\bin\gradle.bat"
if not exist "%GRADLE_BAT%" (
  echo Gradle 8.14 was not found in the local wrapper cache.
  echo Open this project in Android Studio or install Gradle, then run the task again.
  exit /b 1
)
call "%GRADLE_BAT%" %*

