#!/usr/bin/env bash
# Dev-only: play-test the real UI headlessly under Xvfb and save screenshots.
set -euo pipefail
cd "$(dirname "$0")/.."
FX=/usr/share/openjfx/lib
CP="target/local/classes:target/local/test-classes:$FX/javafx.base.jar:$FX/javafx.graphics.jar:$FX/javafx.controls.jar:/usr/share/java/sqlite-jdbc.jar:/usr/share/java/slf4j-api.jar"
OUT="${1:-target/shots}"; SCRIPT="${2:-study}"
mkdir -p target/local/test-classes
javac --release 21 -d target/local/test-classes -cp "$CP" src/test/java/com/ashgrove/escape/dev/ScreenshotTour.java
rm -rf "$OUT" target/tour-data
xvfb-run -a -s "-screen 0 1280x760x24" java -Djava.library.path=/usr/lib/x86_64-linux-gnu/jni \
  -Dprism.order=sw -Descape.dataDir=target/tour-data -cp "$CP" com.ashgrove.escape.dev.ScreenshotTour "$OUT" "$SCRIPT"
