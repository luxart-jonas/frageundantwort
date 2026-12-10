package de.frage.knopf;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Nur eine Einstellungsseite: erklärt den einen Schritt und öffnet die Bedienungshilfen. */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(60, 60, 60, 60);

        TextView text = new TextView(this);
        text.setTextSize(22);
        text.setText("Frage-Knopf\n\n"
                + "Einmal einschalten:\n"
                + "Unten auf den Knopf tippen, dann \"Frage-Knopf\" antippen und einschalten.\n\n"
                + "Danach wirkt der Bluetooth-Knopf wie Tippen auf den Bildschirm, "
                + "solange die Frage-App offen ist.\n\n"
                + "Diese App muss danach nie wieder geöffnet werden.");
        box.addView(text);

        Button knopf = new Button(this);
        knopf.setTextSize(22);
        knopf.setText("Bedienungshilfen öffnen");
        knopf.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        box.addView(knopf);

        setContentView(box);
    }
}
