#!/bin/sh
# Abre o Android Auto (DHU) na tela do T-Cross. Celular no cabo USB.
# No terminal aberto: "speed 10" simula movimento, "speed 0" para, "quit" fecha.
ini="$(cd "$(dirname "$0")" && pwd)/dhu-tcross.ini"
sdk="$HOME/Library/Android/sdk"
"$sdk/platform-tools/adb" -d get-state >/dev/null 2>&1 || { echo "Celular não encontrado. Conecte o cabo USB e aceite a depuração."; exit 1; }
pkill -x desktop-head-unit && sleep 2
cd "$sdk/extras/google/auto" && exec ./desktop-head-unit --usb -c "$ini"
