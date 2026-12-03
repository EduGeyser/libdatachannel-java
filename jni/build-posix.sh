#!/bin/sh
set -eu

classifier=$1
version=$2
build_type=$3
jobs=$4
case "$(uname -s)" in
    FreeBSD) platform=freebsd ;;
    Linux)
        if getconf GNU_LIBC_VERSION >/dev/null 2>&1; then
            platform=linux-glibc
        elif ldd --version 2>&1 | grep -qi musl; then
            platform=linux-musl
        else
            echo "Cannot identify the host libc" >&2
            exit 1
        fi ;;
    *) echo "Build this classifier on its target OS" >&2; exit 1 ;;
esac
if [ "$platform" = freebsd ]; then arch=$(uname -p); else arch=$(uname -m); fi
case "$arch" in
    amd64) arch=x86_64 ;;
    arm64) arch=aarch64 ;;
    armv7*) arch=armv7 ;;
    i?86) arch=x86_32 ;;
    powerpc64le) arch=ppc64le ;;
    powerpc64) arch=ppc64 ;;
esac
if [ "$classifier" != "$platform-$arch" ]; then
    echo "Requested $classifier on $platform-$arch" >&2
    exit 1
fi
output="build/dockcross/$classifier/native"
cmake -S jni -B "$output" -DCMAKE_POLICY_VERSION_MINIMUM=3.5 \
    -DCMAKE_BUILD_TYPE="$build_type" -DPROJECT_VERSION="$version"
cmake --build "$output" --target datachannel-java --parallel "$jobs"
