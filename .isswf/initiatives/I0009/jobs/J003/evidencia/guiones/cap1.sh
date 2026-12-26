# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/capturar.sh
A=$1
pantalla
for v in claro oscuro grande; do
  variante $v; limpia; inicio; pagina $A-bienvenida-$v
  inicio; busca Continuar; toca Continuar 3; pagina $A-ayuda-$v
done
variante claro
