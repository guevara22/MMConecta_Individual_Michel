package cl.michel.mmconecta.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendRetrofitInstance {
    // 10.0.2.2 permite que el emulador acceda al backend ejecutado en este computador.
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val workshopsApi: WorkshopsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WorkshopsApiService::class.java)
    }
}
