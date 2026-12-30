#!/bin/sh
APP_HOME=$(cd "$(dirname "$0")" && pwd)
if command -v gradle >/dev/null 2>&1; then
    exec gradle --project-dir "$APP_HOME" "$@"
fi
exec java -cp "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
