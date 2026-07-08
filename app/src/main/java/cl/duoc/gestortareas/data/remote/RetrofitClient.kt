package cl.duoc.gestortareas.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "https://mock.apidog.com/m1/1332693-1333905-default/"

    val proyectoApi: ProyectoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProyectoApiService::class.java)
    }
}
