package com.uninorte.clienteapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class LogsActivity : AppCompatActivity() {

    private lateinit var listViewLogs: ListView
    private lateinit var repo: LogRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logs)

        listViewLogs = findViewById(R.id.listViewLogs)
        repo = LogRepository(this)

        val logs = repo.listarLogs()

        // lo mostramos simple: una línea por log
        val items = logs.map { log ->
            val icon = if (log.estado == "OK") "✅" else "❌"
            "$icon ${log.fechaHora} | CI: ${log.ci} | ${log.tipo} (${log.cantidadArchivos})"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items
        )
        listViewLogs.adapter = adapter
    }
}
