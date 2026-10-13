#!/bin/bash

set -e
cd "$(dirname "$0")/.."
. tools/_util.sh

WAR="build/dist/ex3/$WAR_NAME.war"
[ -f "$WAR" ] || {
  echo "No $WAR - run tools/package.sh first"
  exit 1
}

TOMCAT="${CATALINA_HOME:-$(ls -d /c/tomcat/apache-tomcat-* 2>/dev/null | sort -V | tail -n 1)}"
case "$(uname -s)" in
  CYGWIN*|MINGW*|MSYS*) TOMCAT=$(cygpath -u "$TOMCAT" 2>/dev/null || echo "$TOMCAT") ;;
esac
[ -d "$TOMCAT/webapps" ] || {
  echo "No Tomcat found. Set CATALINA_HOME to a Tomcat 10.1+ folder (the one holding webapps/)."
  exit 1
}

rm -rf "$TOMCAT/webapps/$WAR_NAME" "$TOMCAT/webapps/$WAR_NAME.war"
cp "$WAR" "$TOMCAT/webapps/"

echo "=== Tomcat: $TOMCAT ==="
echo "    http://localhost:8080/$WAR_NAME/api/health"

case "$(uname -s)" in
  CYGWIN*|MINGW*|MSYS*)
    export CATALINA_HOME=$(cygpath -w "$TOMCAT")
    export JAVA_HOME=$(cygpath -w "$JAVA_HOME_DIR")
    exec cmd //c "$CATALINA_HOME\\bin\\catalina.bat" run
    ;;
    export CATALINA_HOME="$TOMCAT"
    export JAVA_HOME="$JAVA_HOME_DIR"
    exec "$TOMCAT/bin/catalina.sh" run
    ;;
esac
