#!/bin/bash

# Gradle wrapper script

APP_HOME=$(cd "$(dirname "$0")" && pwd)
APP_NAME="Gradle"
APP_CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS="-Xms64m -Xmx512m"

# Use JAVA_HOME if available, otherwise fall back to java
if [ -n "$JAVA_HOME" ]; then
  JAVACMD="$JAVA_HOME/bin/java"
else
  JAVACMD="java"
fi

if [ ! -x "$JAVACMD" ]; then
  echo "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH."
  echo "Please install a JDK or set JAVA_HOME."
  exit 1
fi

# Download Gradle distribution if wrapper jar doesn't exist
if [ ! -f "$APP_CLASSPATH" ]; then
  echo "Downloading Gradle wrapper..."
  DISTRIBUTION_URL=$(grep 'distributionUrl' "$APP_HOME/gradle/wrapper/gradle-wrapper.properties" | cut -d= -f2)
  mkdir -p "$APP_HOME/gradle/wrapper"
  curl -L -o "$APP_CLASSPATH" "$DISTRIBUTION_URL" 2>/dev/null || {
    echo "ERROR: Could not download Gradle distribution from $DISTRIBUTION_URL"
    exit 1
  }
fi

exec "$JAVACMD" $DEFAULT_JVM_OPTS -jar "$APP_CLASSPATH" "$@"
