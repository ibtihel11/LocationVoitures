#!/bin/sh
# Wrapper Maven minimal : telecharge Maven (distributionUrl) au premier lancement, puis l'execute.
set -e
BASE="$(cd "$(dirname "$0")" && pwd)"
PROPS="$BASE/.mvn/wrapper/maven-wrapper.properties"
URL="$(sed -n 's/^distributionUrl=//p' "$PROPS" | tr -d '\r')"
[ -n "$URL" ] || { echo "distributionUrl introuvable dans $PROPS" >&2; exit 1; }
NAME="$(basename "$URL" -bin.zip)"
DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/$NAME"
MVN="$DIR/$NAME/bin/mvn"
if [ ! -x "$MVN" ]; then
  mkdir -p "$DIR"
  echo "Telechargement de Maven : $URL"
  if command -v curl >/dev/null 2>&1; then curl -fsSL "$URL" -o "$DIR/maven.zip"
  else wget -q "$URL" -O "$DIR/maven.zip"; fi
  unzip -q -o "$DIR/maven.zip" -d "$DIR"
  rm -f "$DIR/maven.zip"
  chmod +x "$MVN"
fi
exec "$MVN" "$@"
