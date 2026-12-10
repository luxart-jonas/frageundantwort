package de.frage.knopf;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

import java.util.List;

/**
 * Macht aus "Lauter" vom Bluetooth-Knopf ein Tippen auf die Bildschirmmitte –
 * aber nur, wenn gerade Chrome bzw. die installierte Frage-App vorne ist.
 * Die eigenen Lautstärketasten des Handys bleiben unverändert.
 *
 * Jeder Druck wird ins Android-Protokoll geschrieben (Stichwort "FrageKnopf"),
 * damit man per Kabel nachsehen kann, warum er gewirkt hat oder nicht:
 *   adb logcat -s FrageKnopf
 */
public class KnopfService extends AccessibilityService {

    private static final String TAG = "FrageKnopf";

    /** Zuletzt gesehene App (nur noch als Notlösung, wenn die Fensterliste leer ist). */
    private String vorneApp = "";

    @Override
    protected void onServiceConnected() {
        Log.i(TAG, "Dienst gestartet");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && event.getPackageName() != null) {
            String p = event.getPackageName().toString();
            if (istNormaleApp(p)) vorneApp = p;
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
        if (!knopfTaste) return false;

        boolean druck = event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0;
        InputDevice dev = event.getDevice();
        String geraet = dev == null ? "?" : dev.getName();

        if (!vomBluetoothKnopf(dev)) {
            if (druck) Log.i(TAG, "durchgelassen: Taste " + KeyEvent.keyCodeToString(code) + " vom Handy selbst (" + geraet + ")");
            return false;
        }
        String vorne = vordereApp();
        if (!istFrageApp(vorne)) {
            if (druck) Log.i(TAG, "durchgelassen: vorne ist " + vorne + " (Gerät " + geraet + ")");
            return false;
        }
        if (druck) {
            Log.i(TAG, "tippe: vorne ist " + vorne + " (Gerät " + geraet + ")");
            tippeMitte();
        }
        return true; // Taste schlucken: Lautstärke ändert sich nicht
    }

    private boolean vomBluetoothKnopf(InputDevice dev) {
        if (dev == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return dev.isExternal();
        return dev.getVendorId() != 0; // eingebaute Tasten haben meist keine Hersteller-Nummer
    }

    /**
     * Welche App liegt ganz oben auf dem Bildschirm? Dafür zählen nur echte App-Fenster;
     * Systemleiste, Tastatur, kurze Hinweise und unsichtbare Hilfsfenster werden übergangen.
     * (Früher wurde das "aktive" Fenster gefragt – das war nach einer Weile manchmal ein
     * solches Hilfsfenster, und dann wirkte der Knopf nicht mehr.)
     */
    private String vordereApp() {
        String oben = null;
        int obenLayer = Integer.MIN_VALUE;
        try {
            List<AccessibilityWindowInfo> fenster = getWindows();
            for (AccessibilityWindowInfo w : fenster) {
                if (w.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) continue;
                AccessibilityNodeInfo root = w.getRoot();
                if (root == null || root.getPackageName() == null) continue;
                String p = root.getPackageName().toString();
                if (!istNormaleApp(p)) continue;
                if (w.getLayer() > obenLayer) { obenLayer = w.getLayer(); oben = p; }
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Fensterliste nicht lesbar", e);
        }
        if (oben != null) return oben;

        try {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null && root.getPackageName() != null && istNormaleApp(root.getPackageName().toString())) {
                return root.getPackageName().toString();
            }
        } catch (RuntimeException ignored) { }
        return vorneApp;
    }

    private static boolean istNormaleApp(String p) {
        return !p.equals("com.android.systemui")
                && !p.equals("android")
                && !p.contains("inputmethod")
                && !p.equals(BuildConfig.APPLICATION_ID);
    }

    private static boolean istFrageApp(String p) {
        // Chrome, oder die als App installierte Seite (läuft als org.chromium.webapk.…)
        return p != null && (p.contains("chrome") || p.contains("webapk"));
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
        boolean ok = dispatchGesture(tipp, new GestureResultCallback() {
            @Override public void onCancelled(GestureDescription g) { Log.w(TAG, "Tippen abgebrochen"); }
        }, null);
        if (!ok) Log.w(TAG, "Tippen nicht möglich");
    }
}
