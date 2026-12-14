package edu.upc.dsa.tracksapp;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // 10.0.2.2 es el localhost del PC vist des de l'emulador
    // (si es prova amb un mobil real s'ha de posar la IP del PC)
    public static final String BASE_URL = "http://10.0.2.2:8080/dsaApp/";

    private static Retrofit retrofit;

    public static TracksService getService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(TracksService.class);
    }
}
