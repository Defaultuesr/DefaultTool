@echo off
set APP_HOME=%~dp0
where gradle >nul 2>nul
if %ERRORLEVEL%==0 (
    gradle --project-dir "%APP_HOME%" %*
) else (
    java -cp "%APP_HOME%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
)
