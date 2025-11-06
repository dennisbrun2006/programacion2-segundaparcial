package com.uninorte.clienteapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    // inputs
    private lateinit var etCi: EditText
    private lateinit var etNombre: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etTelefono: EditText

    // botones
    private lateinit var btnFoto1: Button
    private lateinit var btnFoto2: Button
    private lateinit var btnFoto3: Button
    private lateinit var btnEnviar: Button
    private lateinit var btnIrCargaArchivos: Button
    private lateinit var btnVerLogs: Button

    // imageviews
    private lateinit var imgFoto1: ImageView
    private lateinit var imgFoto2: ImageView
    private lateinit var imgFoto3: ImageView

    // archivos y uris
    private var foto1File: File? = null
    private var foto2File: File? = null
    private var foto3File: File? = null

    private var foto1Uri: Uri? = null
    private var foto2Uri: Uri? = null
    private var foto3Uri: Uri? = null

    // launchers cámara
    private val takePictureLauncher1 =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                Toast.makeText(this, "📸 Foto 1 capturada", Toast.LENGTH_SHORT).show()
                foto1Uri?.let { imgFoto1.setImageURI(it) }
            }
        }

    private val takePictureLauncher2 =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                Toast.makeText(this, "📸 Foto 2 capturada", Toast.LENGTH_SHORT).show()
                foto2Uri?.let { imgFoto2.setImageURI(it) }
            }
        }

    private val takePictureLauncher3 =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                Toast.makeText(this, "📸 Foto 3 capturada", Toast.LENGTH_SHORT).show()
                foto3Uri?.let { imgFoto3.setImageURI(it) }
            }
        }

    // permiso cámara
    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // vincular vistas
        etCi = findViewById(R.id.etCi)
        etNombre = findViewById(R.id.etNombre)
        etDireccion = findViewById(R.id.etDireccion)
        etTelefono = findViewById(R.id.etTelefono)

        btnFoto1 = findViewById(R.id.btnFoto1)
        btnFoto2 = findViewById(R.id.btnFoto2)
        btnFoto3 = findViewById(R.id.btnFoto3)
        btnEnviar = findViewById(R.id.btnEnviar)
        btnIrCargaArchivos = findViewById(R.id.btnIrCargaArchivos)
        btnVerLogs = findViewById(R.id.btnVerLogs)

        imgFoto1 = findViewById(R.id.imgFoto1)
        imgFoto2 = findViewById(R.id.imgFoto2)
        imgFoto3 = findViewById(R.id.imgFoto3)

        // botones cámara
        btnFoto1.setOnClickListener { if (tienePermisoCamara()) abrirCamara(1) else pedirPermiso() }
        btnFoto2.setOnClickListener { if (tienePermisoCamara()) abrirCamara(2) else pedirPermiso() }
        btnFoto3.setOnClickListener { if (tienePermisoCamara()) abrirCamara(3) else pedirPermiso() }

        // enviar datos (req 1)
        btnEnviar.setOnClickListener { enviarDatos() }

        // ir a carga múltiple (req 2)
        btnIrCargaArchivos.setOnClickListener {
            startActivity(Intent(this, CargaArchivosActivity::class.java))
        }

        // ver logs (req 3)
        btnVerLogs.setOnClickListener {
            startActivity(Intent(this, LogsActivity::class.java))
        }

        // Botón para refrescar/limpiar los campos
        val btnRefrescar = findViewById<Button>(R.id.btnRefrescar)
        btnRefrescar.setOnClickListener {
            etCi.text.clear()
            etNombre.text.clear()
            etDireccion.text.clear()
            etTelefono.text.clear()
            imgFoto1.setImageDrawable(null)
            imgFoto2.setImageDrawable(null)
            imgFoto3.setImageDrawable(null)
            Toast.makeText(this, "Campos y fotos vaciados", Toast.LENGTH_SHORT).show()
        }


        // req 4: programar tarea periódica
        inicializarWorkManager()
    }

    private fun pedirPermiso() {
        requestCameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun tienePermisoCamara(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun abrirCamara(numFoto: Int) {
        val imageFile = crearImagenTemporal(numFoto)
        val uri = FileProvider.getUriForFile(
            this,
            "com.uninorte.clienteapp.fileprovider",
            imageFile
        )

        when (numFoto) {
            1 -> {
                foto1File = imageFile
                foto1Uri = uri
                takePictureLauncher1.launch(uri)
            }
            2 -> {
                foto2File = imageFile
                foto2Uri = uri
                takePictureLauncher2.launch(uri)
            }
            3 -> {
                foto3File = imageFile
                foto3Uri = uri
                takePictureLauncher3.launch(uri)
            }
        }
    }

    private fun crearImagenTemporal(numFoto: Int): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir("Pictures")
        return File.createTempFile("FOTO${numFoto}_${timeStamp}_", ".jpg", storageDir)
    }

    private fun enviarDatos() {
        val ci = etCi.text.toString().trim()
        val nombre = etNombre.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()

        if (ci.isEmpty() || nombre.isEmpty() || direccion.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        if (foto1File == null || foto2File == null || foto3File == null) {
            Toast.makeText(this, "Tomá las 3 fotos antes de enviar", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val clienteReq = ClienteRequest(ci, nombre, direccion, telefono)
            val json = Gson().toJson(clienteReq)

            val jsonBody = RequestBody.create(
                "application/json; charset=utf-8".toMediaTypeOrNull(),
                json
            )

            val foto1Part = crearMultipart("fotoCasa1", foto1File!!)
            val foto2Part = crearMultipart("fotoCasa2", foto2File!!)
            val foto3Part = crearMultipart("fotoCasa3", foto3File!!)

            val call = RetrofitClient.api.enviarClienteConFotos(
                jsonBody,
                foto1Part,
                foto2Part,
                foto3Part
            )

            val repo = LogRepository(this@MainActivity)

            call.enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@MainActivity,
                            "✅ Enviado correctamente",
                            Toast.LENGTH_SHORT
                        ).show()
                        repo.insertarLog(
                            ci = ci,
                            tipo = "fotos",
                            cantidadArchivos = 3,
                            estado = "OK",
                            detalle = "Envío correcto"
                        )
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "❗Servidor respondió: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        repo.insertarLog(
                            ci = ci,
                            tipo = "fotos",
                            cantidadArchivos = 3,
                            estado = "ERROR",
                            detalle = "HTTP ${response.code()}"
                        )
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(
                        this@MainActivity,
                        "❌ Error al enviar: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    repo.insertarLog(
                        ci = ci,
                        tipo = "fotos",
                        cantidadArchivos = 3,
                        estado = "ERROR",
                        detalle = t.message
                    )
                }
            })
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "⚠️ Error al preparar el envío: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun crearMultipart(nombreCampo: String, file: File): MultipartBody.Part {
        val reqFile = RequestBody.create("image/jpeg".toMediaTypeOrNull(), file)
        return MultipartBody.Part.createFormData(nombreCampo, file.name, reqFile)
    }

    /**
     * Requerimiento 4:
     * programa una tarea periódica que cada 5 minutos
     * ejecuta el SyncWorker (que manda los logs y los borra)
     */
    private fun inicializarWorkManager() {
        val workRequest = PeriodicWorkRequestBuilder<SyncWorker>(
            5, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "SyncLogsWork",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )

        // opcional: sacalo si no querés ver esto cada vez
        Toast.makeText(this, "🔄 Sincronización automática activa", Toast.LENGTH_SHORT).show()
    }
}
