package com.example.uniaccsmartpath


import androidx.activity.enableEdgeToEdge

import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: AcademicViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicialización básica (En un proyecto real usarías Hilt para inyección de dependencias)
        val repository = AcademicRepository(this)
        viewModel = AcademicViewModel(repository)

        observeViewModel()

        // Simular carga del estudiante con ID "123"
        viewModel.loadDataAndPredict("123")
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        // Mostrar ProgressBar
                    }
                    is UiState.Success -> {
                        // Ocultar ProgressBar
                        val mensaje = if (state.isAtRisk) {
                            "¡Atención! Hay riesgo en ${state.data.subject}. Te sugerimos tutorías."
                        } else {
                            "¡Vas por buen camino en ${state.data.subject}!"
                        }
                        Toast.makeText(this@MainActivity, mensaje, Toast.LENGTH_LONG).show()
                    }
                    is UiState.Error -> {
                        // Ocultar ProgressBar y mostrar error
                        Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}