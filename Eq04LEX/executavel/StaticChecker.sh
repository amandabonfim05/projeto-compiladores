#!/bin/sh
# Uso: ./StaticChecker.sh NomeDoFonte   (sem a extensao .262)
java -jar "$(dirname "$0")/StaticChecker.jar" "$@"
