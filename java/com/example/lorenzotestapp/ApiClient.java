package com.example.lorenzotestapp;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private static ApiAccess instance;

    private ApiClient() {
    }

    public static synchronized ApiAccess get() {
        if (instance == null) {
            instance = new Retrofit.Builder()
                    .baseUrl(Session.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiAccess.class);
        }
        return instance;
    }
}
