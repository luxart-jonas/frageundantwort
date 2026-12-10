package de.frage.knopf;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Macht aus "Lauter" vom Bluetooth-Knopf ein Tippen auf die Bildschirmmitte –
 * aber nur, wenn gerade Chrome bzw. die installierte Frage-App vorne ist.
 * Die eigenen Lautstärketasten des Handys bleiben unverändert.
 */
public class KnopfService extends AccessibilityService {

    private String vorneApp = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event.getPackageName() != null) {
            String p = event.getPackageName().toString();
            // Tastatur, Systemleiste usw. nicht als "vorne" zählen
            if (!p.equals("com.android.systemui") && !p.contains("inputmethod")) vorneApp = p;
        }
    }

    @Override
    public void onInterrupt() { }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        boolean knopfTaste = code == KeyEvent.KEYCODE_VOLUME_UP
                || code == KeyEvent.KEYCODE_VOLUME_DOWN
                || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_CAMERA;
        if (!knopfTaste || !vomBluetoothKnopf(event) || !frageAppVorne()) return false;

        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            tippeMitte();
        }
        return true; // Taste schlucken: Lautstärke ändert sich nicht
    }

    private boolean vomBluetoothKnopf(KeyEvent event) {
        InputDevice dev = event.getDevice();
        if (dev == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return dev.isExternal();
        return dev.getVendorId() != 0; // eingebaute Tasten haben meist keine Hersteller-Nummer
    }

    private boolean frageAppVorne() {
        // Bei jedem Druck direkt nachsehen, welche App vorne ist. So klappt es auch
        // sofort, nachdem Android/Xiaomi den Dienst neu gestartet hat.
        String p = vorneApp;
        try {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null && root.getPackageName() != null) {
                String r = root.getPackageName().toString();
                if (!r.equals("com.android.systemui")) p = r;
            }
        } catch (RuntimeException ignored) { }
        // Chrome, oder die als App installierte Seite (läuft als org.chromium.webapk.…)
        return p.contains("chrome") || p.contains("webapk");
    }

    private long letzterTipp = 0;

    private void tippeMitte() {
        long jetzt = System.currentTimeMillis();
        if (jetzt - letzterTipp < 400) return; // manche Knöpfe senden zwei Tasten auf einmal
        letzterTipp = jetzt;

        DisplayMetrics m = getResources().getDisplayMetrics();
        Path pfad = new Path();
        pfad.moveTo(m.widthPixels / 2f, m.heightPixels / 2f);
        GestureDescription tipp = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(pfad, 0, 60))
                .build();
        dispatchGesture(tipp, null, null);
    }
}
