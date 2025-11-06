package com.uninorte.clienteapp

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SyncWorker(appContext: Context, workerParams: WorkerParameters) :
    Worker(appContext, workerParams) {

    private val repo = LogRepository(appContext)

    override fun doWork(): Result {
        try {
            val logs = repo.listarLogs()
            if (logs.isEmpty()) {
                Log.i("SyncWorker", "No hay registros para sincronizar.")
                return Result.success()
            }

            // convertimos los logs a JSON
            val json = Gson().toJson(logs)
            val requestBody = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                json
            )

            // Enviamos con Retrofit
            val call = RetrofitClient.api.enviarLogsAlServidor(requestBody)
            val latch = java.util.concurrent.CountDownLatch(1)
            var success = false

            call.enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Log.i("SyncWorker", "✅ Logs enviados correctamente.")
                        repo.eliminarTodos()
                        success = true
                    } else {
                        Log.e("SyncWorker", "❗ Error HTTP: ${response.code()}")
                    }
                    latch.countDown()
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Log.e("SyncWorker", "❌ Error de red: ${t.message}")
                    latch.countDown()
                }
            })

            latch.await() // Esperamos la respuesta asíncrona
            return if (success) Result.success() else Result.retry()

        } catch (e: Exception) {
            Log.e("SyncWorker", "⚠️ Error general: ${e.message}")
            return Result.retry()
        }
    }
}
