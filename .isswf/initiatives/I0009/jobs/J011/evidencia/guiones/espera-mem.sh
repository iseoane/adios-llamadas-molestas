# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: espera-mem.sh <MB> <segundos>
fin=$((SECONDS+$2)); while :; do m=$(free -m | awk '/^Mem/{print $7}'); [ $m -ge $1 ] && { echo "libre $m"; exit 0; }; [ $SECONDS -ge $fin ] && { echo "sin sitio $m"; exit 9; }; sleep 10; done
