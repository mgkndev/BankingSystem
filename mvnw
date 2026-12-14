#!/usr/bin/env sh
set -eu
SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
PROPERTIES="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties"
DISTRIBUTION_URL="$(sed -n 's/^distributionUrl=//p' "$PROPERTIES" | tr -d '\r')"
ARCHIVE_NAME="${DISTRIBUTION_URL##*/}"
DIST_NAME="${ARCHIVE_NAME%-bin.zip}"
CACHE_ROOT="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists"
MAVEN_HOME="$CACHE_ROOT/$DIST_NAME"
if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  mkdir -p "$CACHE_ROOT"
  TMP_DIR="$(mktemp -d)"
  trap 'rm -rf "$TMP_DIR"' EXIT
  if command -v curl >/dev/null 2>&1; then curl -fsSL "$DISTRIBUTION_URL" -o "$TMP_DIR/$ARCHIVE_NAME"; \
  elif command -v wget >/dev/null 2>&1; then wget -q "$DISTRIBUTION_URL" -O "$TMP_DIR/$ARCHIVE_NAME"; \
  else echo "curl or wget is required to download Maven." >&2; exit 1; fi
  unzip -q "$TMP_DIR/$ARCHIVE_NAME" -d "$TMP_DIR"
  [ -x "$TMP_DIR/$DIST_NAME/bin/mvn" ] || { echo "Invalid Maven archive." >&2; exit 1; }
  rm -rf "$MAVEN_HOME"
  mv "$TMP_DIR/$DIST_NAME" "$MAVEN_HOME"
fi
exec "$MAVEN_HOME/bin/mvn" "$@"
