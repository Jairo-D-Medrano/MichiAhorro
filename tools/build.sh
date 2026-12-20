#!/usr/bin/env bash
# Genera todo desde src/index.html:  web/  y  android/app/src/main/assets/
# Uso: bash tools/build.sh   (agrega --sin-iconos si no tienes playwright + Chrome)
set -e
cd "$(dirname "$0")/.."
python3 tools/build.py
cp tools/gradle-wrapper/gradlew tools/gradle-wrapper/gradlew.bat android/
mkdir -p android/gradle/wrapper && cp tools/gradle-wrapper/gradle/wrapper/* android/gradle/wrapper/ && chmod +x android/gradlew
if [ "${1:-}" != "--sin-iconos" ]; then python3 tools/iconos.py; fi
echo "listo: web/ y android/"
