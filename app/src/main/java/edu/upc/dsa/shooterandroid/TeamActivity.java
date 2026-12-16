package edu.upc.dsa.shooterandroid;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Minimo 2 - EJ2: muestra los miembros del equipo del usuario logueado. */
public class TeamActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team);

        TextView textTeam = findViewById(R.id.textTeam);
        RecyclerView recycler = findViewById(R.id.recyclerMembers);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        String jugadorId = getIntent().getStringExtra("jugadorId");
        if (jugadorId == null) {
            jugadorId = getSharedPreferences(SplashActivity.PREFS, MODE_PRIVATE)
                    .getString(SplashActivity.CLAVE_JUGADOR_ID, "1");
        }

        ApiClient.getService().getTeam(jugadorId).enqueue(new Callback<Team>() {
            @Override
            public void onResponse(Call<Team> call, Response<Team> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Team team = response.body();
                    textTeam.setText("Equipo: " + team.getTeam());
                    recycler.setAdapter(new MemberAdapter(team.getMembers()));
                } else {
                    textTeam.setText("Error " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Team> call, Throwable t) {
                textTeam.setText("No se ha podido conectar con el servidor");
            }
        });
    }
}
