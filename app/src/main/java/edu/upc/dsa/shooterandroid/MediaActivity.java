package edu.upc.dsa.shooterandroid;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Pantalla con todos los videos de soporte (GET /media)
public class MediaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media);

        TextView textMedia = findViewById(R.id.textMedia);
        RecyclerView recycler = findViewById(R.id.recyclerVideos);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        ApiClient.getService().getMedia().enqueue(new Callback<List<Video>>() {
            @Override
            public void onResponse(Call<List<Video>> call, Response<List<Video>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    textMedia.setText("Videos de soporte");
                    recycler.setAdapter(new VideoAdapter(response.body()));
                } else {
                    textMedia.setText("Error " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Video>> call, Throwable t) {
                textMedia.setText("No se ha podido conectar con el servidor");
            }
        });
    }
}
