package edu.upc.dsa.shooterandroid;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        String jugadorId = getIntent().getStringExtra("jugadorId");

        Button buttonTienda = findViewById(R.id.buttonTienda);

        buttonTienda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MenuActivity.this, TiendaActivity.class);

                intent.putExtra("jugadorId", jugadorId);
                startActivity(intent);
            }
        });
        Button buttonPerfil = findViewById(R.id.buttonPerfil);

        buttonPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MenuActivity.this, PerfilActivity.class);

                intent.putExtra("jugadorId", jugadorId);
                startActivity(intent);
            }
        });
        Button buttonClasificacion = findViewById(R.id.buttonClasificacion);

        buttonClasificacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(
                        MenuActivity.this, ClasificacionActivity.class);
                startActivity(intent);
            }
        });
        // Minimo 2 - EJ2: abrir la pantalla del equipo
        Button buttonEquipo = findViewById(R.id.buttonEquipo);
        buttonEquipo.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, TeamActivity.class);
            intent.putExtra("jugadorId", jugadorId);
            startActivity(intent);
        });
        Button buttonJugar = findViewById(R.id.buttonJugar);

        buttonJugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Toast.makeText(MenuActivity.this,
                        "El juego estará disponible próximamente",
                        Toast.LENGTH_SHORT).show();
            }
        });
        Button buttonCerrarSesion = findViewById(R.id.buttonCerrarSesion);

        buttonCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}