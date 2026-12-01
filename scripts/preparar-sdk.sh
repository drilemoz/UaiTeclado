#!/usr/bin/env bash
set -euo pipefail
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$sdk" || ! -d "$sdk" ]]; then
  echo '::error::Android SDK não encontrado no runner.'
  exit 1
fi
export ANDROID_HOME="$sdk" ANDROID_SDK_ROOT="$sdk"
if [[ -n "${GITHUB_ENV:-}" ]]; then
  printf 'ANDROID_HOME=%s\nANDROID_SDK_ROOT=%s\n' "$sdk" "$sdk" >> "$GITHUB_ENV"
fi
packages=()
[[ -f "$sdk/platforms/android-36/android.jar" ]] || packages+=('platforms;android-36')
[[ -x "$sdk/build-tools/36.0.0/apksigner" && -x "$sdk/build-tools/36.0.0/aapt2" ]] || packages+=('build-tools;36.0.0')
if (( ${#packages[@]} )); then
  manager="$sdk/cmdline-tools/latest/bin/sdkmanager"
  if [[ ! -x "$manager" ]]; then
    echo '::error::sdkmanager moderno não encontrado.'
    exit 1
  fi
  # As ferramentas recentes podem requerer Java 21; o Gradle permanece no JDK 17.
  if [[ -n "${JAVA_HOME_21_X64:-}" ]]; then
    export JAVA_HOME="$JAVA_HOME_21_X64"
    export PATH="$JAVA_HOME/bin:$PATH"
  fi
  "$manager" --sdk_root="$sdk" "${packages[@]}"
fi
[[ -f "$sdk/platforms/android-36/android.jar" && -x "$sdk/build-tools/36.0.0/apksigner" && -x "$sdk/build-tools/36.0.0/aapt2" ]] || {
  echo '::error::SDK 36 ou Build Tools 36.0.0 incompletos.'
  exit 1
}
echo 'SDK 36 e Build Tools 36.0.0 disponíveis.'
