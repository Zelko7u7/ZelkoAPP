package com.example.zelkoapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerViewHistorial: RecyclerView
    private lateinit var textViewHistorialUsuario: TextView
    private lateinit var dbHelper: DatabaseHelper
    private var nombreUsuario: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        recyclerViewHistorial = findViewById(R.id.recyclerViewHistorial)
        textViewHistorialUsuario = findViewById(R.id.textViewTitulo)
        val buttonVolver: Button = findViewById(R.id.buttonVolver)

        dbHelper = DatabaseHelper(this)
        nombreUsuario = intent.getStringExtra("nombreUsuario")

        if (nombreUsuario.isNullOrEmpty()) {
            finish()
            return
        }

        textViewHistorialUsuario.text = "Historial de: $nombreUsuario"

        val historial = dbHelper.obtenerHistorial(nombreUsuario!!)
        val adapter = HistorialAdapter(historial)

        recyclerViewHistorial.layoutManager = LinearLayoutManager(this)
        recyclerViewHistorial.adapter = adapter

        buttonVolver.setOnClickListener {
            finish()
        }
    }
}
