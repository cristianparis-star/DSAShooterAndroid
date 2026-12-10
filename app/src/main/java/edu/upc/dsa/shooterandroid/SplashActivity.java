package edu.upc.dsa.shooterandroid;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Pantalla de bienvenida (issue #54 de PolMC100/DSA-Proyecto).
 *
 * Es la primera actividad que se abre (LAUNCHER en el AndroidManifest).
 * Enseña el logo un momento y decide a dónde ir:
 *   - si en SharedPreferences hay un jugador guardado (sesión recordada) -> tienda con ese jugador;
 *   - si no -> pantalla de registro (MainActivity).
 * Después se cierra con finish() para que el botón "atrás" no vuelva al splash.
 */
public class SplashActivity extends AppCompatActivity {

    /** Fichero y clave donde MainActivity guarda el jugador tras registrarse. */
    public static final String PREFS = "dsa_prefs";
    public static final String CLAVE_JUGADOR_ID = "jugadorId";

    private static final long DURACION_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable irALaSiguiente = this::irALaSiguientePantalla;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        handler.postDelayed(irALaSiguiente, DURACION_MS);
    }

    @Override
    protected void onDestroy() {
        // Si el usuario sale durante el splash, no abrimos otra pantalla después.
        handler.removeCallbacks(irALaSiguiente);
        super.onDestroy();
    }

    private void irALaSiguientePantalla() {
        String jugadorId = jugadorGuardado();
        Intent intent;
        if (jugadorId != null) {
            intent = new Intent(this, TiendaActivity.class);
            intent.putExtra("jugadorId", jugadorId);
        } else {
            intent = new Intent(this, MainActivity.class);
        }
        startActivity(intent);
        finish();
    }

    /** Id del jugador guardado tras el registro, o null si no hay sesión. */
    private String jugadorGuardado() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String id = prefs.getString(CLAVE_JUGADOR_ID, null);
        return (id == null || id.isEmpty()) ? null : id;
    }
}