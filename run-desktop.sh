#!/bin/bash
# Build and run the AnteaterSimulator desktop game.
# Works from the VS Code flatpak container via host-spawn.

set -e

JAVA=/home/michal/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/java/java-runtime-gamma/bin/java
GRADLE=/home/michal/.gradle/wrapper/dists/gradle-8.11.1-bin/bpt9gzteqjrbo1mjrsomdt32c/gradle-8.11.1/bin/gradle
JAVA_HOME=/home/michal/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/java/java-runtime-gamma
PROJECT_DIR="$(dirname "$(readlink -f "$0")")"
ASSETS="$PROJECT_DIR/assets"
JAR="$PROJECT_DIR/desktop/build/libs/AnteaterSimulator-desktop-1.0.jar"

echo "==> Building..."
host-spawn env \
  JAVA_HOME="$JAVA_HOME" \
  GRADLE_USER_HOME=/home/michal/.gradle \
  "$GRADLE" -p "$PROJECT_DIR" :desktop:jar --no-daemon -q

echo "==> Launching..."
host-spawn flatpak run \
  --filesystem=home \
  --command=bash \
  org.prismlauncher.PrismLauncher \
  -c "cd '$ASSETS' && '$JAVA' -jar '$JAR'"
