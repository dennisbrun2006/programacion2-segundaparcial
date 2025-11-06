package com.uninorte.clienteapp

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class CargaArchivosActivity : AppCompatActivity() {

    private lateinit var etCiArchivos: EditText
    private lateinit var btnSeleccionarArchivos: Button
    private lateinit var tvArchivosSeleccionados: TextView
    private lateinit var btnEnviarZip: Button

    private var urisSeleccionados: List<Uri> = emptyList()

    private val seleccionarArchivosLauncher =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris != null && uris.isNotEmpty()) {
                urisSeleccionados = uris
                val nombres = uris.map { obtenerNombreArchivo(it) ?: it.lastPathSegment ?: "archivo" }
                tvArchivosSeleccionados.text = nombres.joinToString("\n")
            } else {
                tvArchivosSeleccionados.text = "(ningún archivo seleccionado)"
                urisSeleccionados = emptyList()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_carga_archivos)

        etCiArchivos = findViewById(R.id.etCiArchivos)
        btnSeleccionarArchivos = findViewById(R.id.btnSeleccionarArchivos)
        tvArchivosSeleccionados = findViewById(R.id.tvArchivosSeleccionados)
        btnEnviarZip = findViewById(R.id.btnEnviarZip)

        btnSeleccionarArchivos.setOnClickListener {
            seleccionarArchivosLauncher.launch(arrayOf("*/*"))
        }

        btnEnviarZip.setOnClickListener {
            enviarZip()
        }
    }

    private fun enviarZip() {
        val ci = etCiArchivos.text.toString().trim()
        if (ci.isEmpty()) {
            Toast.makeText(this, "Ingresá el CI", Toast.LENGTH_SHORT).show()
            return
        }
        if (urisSeleccionados.isEmpty()) {
            Toast.makeText(this, "Seleccioná al menos un archivo", Toast.LENGTH_SHORT).show()
            return
        }

        val zipFile = crearZipDesdeUris(urisSeleccionados)
        if (zipFile == null) {
            Toast.makeText(this, "No se pudo crear el ZIP", Toast.LENGTH_SHORT).show()
            return
        }

        val ciBody = RequestBody.create("text/plain".toMediaTypeOrNull(), ci)
        val zipRequestBody = RequestBody.create("application/zip".toMediaTypeOrNull(), zipFile)
        val zipPart = MultipartBody.Part.createFormData("archivoZip", zipFile.name, zipRequestBody)

        val call = RetrofitClient.apiSubidaZip.enviarZipCliente(ciBody, zipPart)
        val repo = LogRepository(this@CargaArchivosActivity)

        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@CargaArchivosActivity,
                        "✅ ZIP enviado correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    repo.insertarLog(
                        ci = ci,
                        tipo = "zip",
                        cantidadArchivos = urisSeleccionados.size,
                        estado = "OK",
                        detalle = "ZIP enviado correctamente"
                    )
                } else {
                    Toast.makeText(
                        this@CargaArchivosActivity,
                        "❗Servidor respondió: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    repo.insertarLog(
                        ci = ci,
                        tipo = "zip",
                        cantidadArchivos = urisSeleccionados.size,
                        estado = "ERROR",
                        detalle = "HTTP ${response.code()}"
                    )
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Toast.makeText(
                    this@CargaArchivosActivity,
                    "❌ Error al enviar: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
                repo.insertarLog(
                    ci = ci,
                    tipo = "zip",
                    cantidadArchivos = urisSeleccionados.size,
                    estado = "ERROR",
                    detalle = t.message
                )
            }
        })
    }

    /**
     * Crea un archivo ZIP temporal en cache a partir de una lista de URIs
     */
    private fun crearZipDesdeUris(uris: List<Uri>): File? {
        return try {
            val zipFile = File(cacheDir, "archivos_cliente.zip")
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                for (uri in uris) {
                    val nombre = obtenerNombreArchivo(uri) ?: "archivo_${System.currentTimeMillis()}"
                    zos.putNextEntry(ZipEntry(nombre))
                    val inputStream = contentResolver.openInputStream(uri)
                    copiarStream(inputStream, zos)
                    zos.closeEntry()
                }
            }
            zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun copiarStream(input: InputStream?, output: ZipOutputStream) {
        if (input == null) return
        input.use { inp ->
            val buffer = ByteArray(4096)
            var len: Int
            while (true) {
                len = inp.read(buffer)
                if (len == -1) break
                output.write(buffer, 0, len)
            }
        }
    }

    private fun obtenerNombreArchivo(uri: Uri): String? {
        var nombre: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst() && nameIndex >= 0) {
                nombre = it.getString(nameIndex)
            }
        }
        return nombre
    }
}
