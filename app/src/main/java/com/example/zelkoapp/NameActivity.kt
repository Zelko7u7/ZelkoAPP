package com.example.zelkoapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NameActivity : AppCompatActivity() {
    private val TAG = "NameActivity"
    private lateinit var editTextName: EditText
    private lateinit var buttonGuardar: Button
    private lateinit var textViewUsuarioActual: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_name)

        editTextName = findViewById(R.id.editTextName)
        buttonGuardar = findViewById(R.id.buttonGuardar)
        textViewUsuarioActual = findViewById(R.id.textViewUsuarioActual)

        // Mostrar el usuario actual si ya existe
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val nombreActual = prefs.getString(
            "nombreUsuario",
            getString(R.string.usuario_desconocido)
        )
        textViewUsuarioActual.text =
            getString(R.string.usuario_actual_con_nombre, nombreActual)

        buttonGuardar.setOnClickListener {
            val nombre = editTextName.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(
                    this,
                    getString(R.string.ingrese_un_nombre),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            try {
                // Guardar nombre en SharedPreferences
                getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    .edit()
                    .putString("nombreUsuario", nombre)
                    .apply()

                // Abrir MainActivity
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } catch (e: Exception) {
                Log.e(TAG, "Error guardando nombre", e)
                Toast.makeText(
                    this,
                    getString(R.string.error_guardar),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
