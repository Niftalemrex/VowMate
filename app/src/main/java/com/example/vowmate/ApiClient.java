// ApiClient.java
package com.example.vowmate;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static Retrofit retrofit;

    // Base URL loaded from BuildConfig or environment variable
    private static String getBaseUrl() {
        // Use BuildConfig or .env config
        // set via gradle buildConfigField
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(getBaseUrl())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}