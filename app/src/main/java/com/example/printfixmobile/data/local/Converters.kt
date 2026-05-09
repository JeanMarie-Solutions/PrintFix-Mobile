package com.example.printfixmobile.data.local

import androidx.room.TypeConverter
import com.example.printfixmobile.domain.models.DuplexMode
import com.example.printfixmobile.domain.models.ProcessingStatus

class Converters {
    @TypeConverter
    fun fromDuplexMode(value: DuplexMode): String = value.name

    @TypeConverter
    fun toDuplexMode(value: String): DuplexMode = DuplexMode.valueOf(value)

    @TypeConverter
    fun fromProcessingStatus(value: ProcessingStatus): String = value.name

    @TypeConverter
    fun toProcessingStatus(value: String): ProcessingStatus = ProcessingStatus.valueOf(value)
}
