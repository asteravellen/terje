#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE_REPO="https://github.com/berilevi/proot-static.git"
SOURCE_COMMIT="6f8ebfd8e24887dfba64c3f2d7d5fe9dc059b60e"
NDK="${ANDROID_NDK_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}/ndk/28.2.13676358}"
WORK_DIR="${TMPDIR:-/tmp}/terje-proot-build"
ARTIFACTS="$WORK_DIR/dist/aarch64"

if [[ ! -d "$NDK" ]]; then
  echo "Android NDK 28.2.13676358 not found: $NDK" >&2
  exit 1
fi
for tool in git python3 make readelf; do
  command -v "$tool" >/dev/null || { echo "Missing build tool: $tool" >&2; exit 1; }
done

rm -rf "$WORK_DIR"
mkdir -p "$WORK_DIR"
git init "$WORK_DIR/source"
git -C "$WORK_DIR/source" remote add origin "$SOURCE_REPO"
git -C "$WORK_DIR/source" fetch --depth 1 origin "$SOURCE_COMMIT"
git -C "$WORK_DIR/source" checkout --detach FETCH_HEAD

NDK="$NDK" API=26 ARCH=aarch64 \
  OUT="$WORK_DIR/build" \
  REPO_ARTIFACT_DIR="$ARTIFACTS" \
  bash "$WORK_DIR/source/tools/build-static-aarch64.sh"

DEST="$ROOT_DIR/app/src/main/jniLibs/arm64-v8a"
mkdir -p "$DEST"
install -m 0755 "$ARTIFACTS/proot" "$DEST/libproot.so"
install -m 0755 "$ARTIFACTS/loader" "$DEST/libproot-loader.so"
if [[ -f "$ARTIFACTS/loader32" ]]; then
  install -m 0755 "$ARTIFACTS/loader32" "$DEST/libproot-loader32.so"
fi

readelf -h "$DEST/libproot.so" | grep -q "AArch64"
readelf -h "$DEST/libproot-loader.so" | grep -q "AArch64"
chmod 0755 "$DEST"/*.so
sha256sum "$DEST"/*.so
