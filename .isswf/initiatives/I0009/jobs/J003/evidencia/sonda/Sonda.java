// SPDX-License-Identifier: GPL-3.0-or-later
package ejemplo.sonda;

import android.accessibilityservice.AccessibilityService;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Servicio de accesibilidad sin voz: anota en {@code logcat -s SONDA} cada cambio de contenido de la app
 * y, si su fuente es una región anunciada o está dentro de una, lo que se lee en esa región.
 */
public class Sonda extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent suceso) {
        if (!"io.github.iseoane.adiosllamadas".contentEquals(String.valueOf(suceso.getPackageName()))) return;
        if (suceso.getEventType() != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) return;
        AccessibilityNodeInfo nodo = suceso.getSource();
        while (nodo != null && nodo.getLiveRegion() == 0) nodo = nodo.getParent();
        if (nodo == null) {
            Log.i("SONDA", "cambio fuera de una región, tipo " + suceso.getContentChangeTypes());
            return;
        }
        nodo.refresh();
        StringBuilder texto = new StringBuilder();
        leer(nodo, texto);
        Log.i("SONDA", "ANUNCIADO tipo " + suceso.getContentChangeTypes() + ": " + texto);
    }

    private static void leer(AccessibilityNodeInfo nodo, StringBuilder texto) {
        CharSequence propio = nodo.getText() != null ? nodo.getText() : nodo.getContentDescription();
        if (propio != null) texto.append(propio).append(" / ");
        for (int i = 0; i < nodo.getChildCount(); i++) {
            AccessibilityNodeInfo hijo = nodo.getChild(i);
            if (hijo != null) leer(hijo, texto);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
