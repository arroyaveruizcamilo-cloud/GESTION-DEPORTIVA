#!/usr/bin/env bash
set -euo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$RAIZ"

if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA="$JAVA_HOME/bin/java"
    JAVAC="$JAVA_HOME/bin/javac"
elif command -v java >/dev/null 2>&1 && command -v javac >/dev/null 2>&1; then
    JAVA="java"
    JAVAC="javac"
elif [ -x /tmp/opencode/jdk/bin/java ]; then
    JAVA="/tmp/opencode/jdk/bin/java"
    JAVAC="/tmp/opencode/jdk/bin/javac"
else
    echo "No se encontró un JDK. Instale Java 8 o superior." >&2
    exit 1
fi

mkdir -p out data

mapfile -t FUENTES < <(find src -name '*.java' -type f | sort)
"$JAVAC" -cp "lib/*" -d out "${FUENTES[@]}"

PUERTO="${1:-${PORT:-8080}}"
echo "Iniciando Atlético Deportivo FC en http://localhost:$PUERTO"
exec "$JAVA" -cp "out:lib/*" com.clubfutbol.WebMain "$PUERTO"
