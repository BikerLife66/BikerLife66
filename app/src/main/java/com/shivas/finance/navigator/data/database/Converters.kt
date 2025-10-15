package com.shivas.finance.navigator.data.database

import androidx.room.TypeConverter
import com.shivas.finance.navigator.data.model.PredictionAction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    
    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.format(formatter)
    }
    
    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it, formatter) }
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