#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
TOMCAT_HOME=${TOMCAT_HOME:-/usr/local/apache/apache-tomcat-9}
SERVLET_JAR=${SERVLET_JAR:-$TOMCAT_HOME/lib/servlet-api.jar}
PROPS=$ROOT/web/WEB-INF/db.properties

if [ ! -f "$SERVLET_JAR" ]; then
  echo "servlet-api jar not found at $SERVLET_JAR" >&2
  echo "Set TOMCAT_HOME or SERVLET_JAR." >&2
  exit 1
fi

if [ ! -f "$PROPS" ]; then
  echo "Create $PROPS from db.properties.example and set jdbc.password." >&2
  exit 1
fi

rm -rf "$ROOT/build"
mkdir -p "$ROOT/build/classes" "$ROOT/build/war/WEB-INF/classes" "$ROOT/build/war/WEB-INF"

find "$ROOT/src" -name '*.java' > "$ROOT/build/sources.txt"
javac --release 17 -encoding UTF-8 -cp "$SERVLET_JAR" -d "$ROOT/build/classes" @"$ROOT/build/sources.txt"

cp -R "$ROOT/build/classes/." "$ROOT/build/war/WEB-INF/classes/"
cp "$ROOT/web/WEB-INF/web.xml" "$ROOT/build/war/WEB-INF/web.xml"
cp "$PROPS" "$ROOT/build/war/WEB-INF/classes/db.properties"

jar cf "$ROOT/build/fielddesk.war" -C "$ROOT/build/war" .
echo "Built $ROOT/build/fielddesk.war"
