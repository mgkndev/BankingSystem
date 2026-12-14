#!/usr/bin/env sh
set -eu

SCRIPT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
PROPERTIES="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$PROPERTIES" ]; then
  echo "ERROR: Maven wrapper configuration not found: $PROPERTIES" >&2
  exit 1
fi

DISTRIBUTION_URL="$(sed -n 's/^distributionUrl=//p' "$PROPERTIES" | tr -d '\r')"
if [ -z "$DISTRIBUTION_URL" ]; then
  echo "ERROR: distributionUrl is missing from maven-wrapper.properties." >&2
  exit 1
fi

ARCHIVE_NAME="${DISTRIBUTION_URL##*/}"
case "$ARCHIVE_NAME" in
  *-bin.zip) DIST_NAME="${ARCHIVE_NAME%-bin.zip}" ;;
  *) echo "ERROR: Unsupported Maven archive: $ARCHIVE_NAME" >&2; exit 1 ;;
esac

CACHE_ROOT="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists"
MAVEN_HOME="$CACHE_ROOT/$DIST_NAME"

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  echo "Maven $DIST_NAME is not installed. Downloading it now..."
  mkdir -p "$CACHE_ROOT"
  TMP_DIR="$(mktemp -d)"
  trap 'rm -rf "$TMP_DIR"' EXIT HUP INT TERM

  if command -v curl >/dev/null 2>&1; then
    curl -fL --retry 2 "$DISTRIBUTION_URL" -o "$TMP_DIR/$ARCHIVE_NAME"
  elif command -v wget >/dev/null 2>&1; then
    wget "$DISTRIBUTION_URL" -O "$TMP_DIR/$ARCHIVE_NAME"
  else
    echo "ERROR: curl or wget is required to download Maven." >&2
    exit 1
  fi

  if ! command -v unzip >/dev/null 2>&1; then
    echo "ERROR: unzip is required to extract Maven." >&2
    exit 1
  fi
  unzip -q "$TMP_DIR/$ARCHIVE_NAME" -d "$TMP_DIR"
  if [ ! -x "$TMP_DIR/$DIST_NAME/bin/mvn" ]; then
    echo "ERROR: Downloaded Maven archive is invalid." >&2
    exit 1
  fi
  rm -rf "$MAVEN_HOME"
  mv "$TMP_DIR/$DIST_NAME" "$MAVEN_HOME"
fi

exec "$MAVEN_HOME/bin/mvn" "$@"
