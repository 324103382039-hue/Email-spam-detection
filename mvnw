#!/bin/sh
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
MAVEN_EXEC="$PROJECT_DIR/maven/apache-maven-3.9.6/bin/mvn"

if [ -f "$MAVEN_EXEC" ]; then
    exec "$MAVEN_EXEC" "$@"
elif command -v mvn >/dev/null 2>&1; then
    exec mvn "$@"
else
    echo "[ERROR] Maven not found. Please install Maven or Java."
    exit 1
fi
