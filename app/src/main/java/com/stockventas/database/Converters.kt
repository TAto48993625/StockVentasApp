package com.stockventas.database

import androidx.room.TypeConverter
import com.stockventas.models.MovementType

class Converters {
    
    @TypeConverter
    fun fromMovementType(value: MovementType): String {
        return value.name
    }
    
    @TypeConverter
    fun toMovementType(value: String): MovementType {
        return MovementType.valueOf(value)
    }
}
