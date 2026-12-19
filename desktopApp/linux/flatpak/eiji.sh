#!/bin/sh
APP_DIR="$(dirname "$(readlink -f "$0")")"
EXECUTABLE="$APP_DIR/app/bin/Eiji"
exec "$EXECUTABLE" "$@"
