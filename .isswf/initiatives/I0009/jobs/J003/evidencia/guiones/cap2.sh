# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/capturar.sh
A=$1
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
pantalla
for v in claro oscuro grande; do
  variante $v
  sh_ cmd statusbar expand-notifications; sleep 3; pagina $A-avisos-$v; textos > $S/avisos-$v.txt; sh_ cmd statusbar collapse; sleep 2
  ficha 9999; pagina $A-historial-$v
  ficha $(id 400123456); pagina $A-detalle-400-$v
  ficha $(id 912345678); pagina $A-detalle-quien-era-$v
  ficha $(id 612345678); pagina $A-detalle-devolucion-$v
  ficha $(id 600000000); pagina $A-detalle-estafa-$v
  ficha $(id 600000001); pagina $A-detalle-silenciado-$v
  inicio; toca Ajustes 3; pagina $A-ajustes-$v
  inicio; toca Ajustes 3; busca 'Guardar o compartir mis llamadas'; toca 'Guardar o compartir mis llamadas' 3; pagina $A-exportar-$v
done
variante claro
