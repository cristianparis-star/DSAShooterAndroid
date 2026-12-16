package edu.upc.dsa.shooterandroid;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    // 10.0.2.2 es el localhost del PC visto desde el emulador.
    // Cuando la ruta este desplegada se puede cambiar por https://dsa6.upc.edu/dsaApp/
    public static final String BASE_URL = "http://10.0.2.2:8080/dsaApp/";

    private static Retrofit retrofit;

    public static ApiService getService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
