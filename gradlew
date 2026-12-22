#!/bin/sh
# Minimal Gradle wrapper launcher. Run `gradle wrapper` locally or in Android Studio
# to regenerate gradle/wrapper/gradle-wrapper.jar when offline.
if [ -f "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" ]; then
    exec java -jar "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" "$@"
elif command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
else
    echo "Error: gradle-wrapper.jar not found and system 'gradle' is not on PATH." >&2
    echo "Open the project in Android Studio or run 'gradle wrapper' with Gradle 8.9+." >&2
    exit 1
fi
