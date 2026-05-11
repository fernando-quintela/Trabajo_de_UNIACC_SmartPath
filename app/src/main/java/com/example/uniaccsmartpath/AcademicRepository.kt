package com.example.uniaccsmartpath

import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import android.content.Context

class AcademicRepository(private val context: Context) {

    private val database = FirebaseDatabase.getInstance().reference

    // Función para obtener datos desde Firebase usando Corrutinas
    suspend fun getStudentData(studentId: String): StudentData? {
        return try {
            val snapshot = database.child("students").child(studentId).get().await()
            snapshot.getValue(StudentData::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // Cargar el modelo TFLite de la carpeta assets
    private fun loadModelFile(): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd("uniacc_predictor.tflite")
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    // Inferencia con TensorFlow Lite
    fun predictRisk(grade: Float, hours: Float): Boolean {
        val interpreter = Interpreter(loadModelFile())
        val input = arrayOf(floatArrayOf(grade, hours))
        val output = arrayOf(floatArrayOf(0f))

        interpreter.run(input, output)
        interpreter.close()

        // Si el valor es mayor a 0.5, consideramos que hay riesgo académico
        return output[0][0] > 0.5f
    }
}