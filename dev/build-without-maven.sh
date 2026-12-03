#!/usr/bin/env bash
# Local build without Maven (used in environments where Maven Central is unreachable).
# Requires: JDK 21, and JavaFX / SQLite JDBC / JUnit jars (Ubuntu: openjfx, libxerial-sqlite-jdbc-java, libslf4j-java, junit5).
set -euo pipefail
cd "$(dirname "$0")/.."
FX=/usr/share/openjfx/lib
CP="$FX/javafx.base.jar:$FX/javafx.graphics.jar:$FX/javafx.controls.jar:/usr/share/java/sqlite-jdbc.jar:/usr/share/java/slf4j-api.jar"
JNI="-Djava.library.path=/usr/lib/x86_64-linux-gnu/jni"
rm -rf target/local && mkdir -p target/local/classes target/local/test-classes
javac --release 21 -Xlint:all -Xlint:-serial -Xlint:-path -d target/local/classes -cp "$CP" $(find src/main/java -name '*.java')
if [ "${1:-}" != "--no-tests" ]; then
  javac --release 21 -d target/local/test-classes -cp "target/local/classes:$CP:/usr/share/java/junit-platform-console-standalone.jar" $(find src/test/java -name '*.java')
  java $JNI -jar /usr/share/java/junit-platform-console-standalone.jar \
    -cp "target/local/classes:target/local/test-classes:$CP" --scan-classpath --disable-banner --details=summary
fi
