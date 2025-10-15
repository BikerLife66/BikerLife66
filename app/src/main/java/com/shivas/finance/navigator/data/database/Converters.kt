package com.shivas.finance.navigator.data.database

import androidx.room.TypeConverter
import com.shivas.finance.navigator.data.model.PredictionAction
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale

class Converters {
    private val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    
    @TypeConverter
    fun fromDate(value: Date?): String? {
        return value?.let { formatter.format(it) }
    }
    
    @TypeConverter
    fun toDate(value: String?): Date? {
        return value?.let { 
            try {
                formatter.parse(it)
            } catch (e: Exception) {
                null
            }
        }
    }
    
    @TypeConverter
    fun fromPredictionAction(value: PredictionAction?): String? {
        return value?.name
    }
    
    @TypeConverter
    fun toPredictionAction(value: String?): PredictionAction? {
        return value?.let { PredictionAction.valueOf(it) }
    }
}