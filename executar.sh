#!/usr/bin/env sh
# Compila e executa o projeto (Linux / macOS / Git Bash)
#   ./executar.sh        -> menu interativo
#   ./executar.sh demo   -> roteiro automático de demonstração
set -e
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out pousada.Main "$@"
