package com.example.parteincidenciacompose.data

import androidx.room.TypeConverter
import com.example.parteincidenciacompose.model.Incidencia
import com.example.parteincidenciacompose.model.Tarea
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object ParteConverters {
    private val gson = Gson()

    @TypeConverter
    fun tareasToJson(tareas: List<Tarea>): String = gson.toJson(tareas)
    
    @TypeConverter
    fun incidenciasToJson(incidencias: List<Incidencia>): String = gson.toJson(incidencias)

    @TypeConverter
    fun tareasFromJson(json: String): List<Tarea> {
        return try {
            gson.fromJson(json, object : TypeToken<List<Tarea>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            android.util.Log.e("ParteConverters", "Error al convertir tareas desde JSON: $json", e)
            emptyList()
        }
    }

    @TypeConverter
    fun incidenciasFromJson(json: String): List<Incidencia> {
        return try {
            gson.fromJson(json, object : TypeToken<List<Incidencia>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            android.util.Log.e("ParteConverters", "Error al convertir incidencias desde JSON: $json", e)
            emptyList()
        }
    }
}
