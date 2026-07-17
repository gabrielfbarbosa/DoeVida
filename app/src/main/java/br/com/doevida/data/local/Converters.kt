package br.com.doevida.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * LocalDate é persistido como epoch day (dias desde 1970-01-01): inteiro compacto,
 * ordenável direto em SQL e imune a fuso horário — diferente de salvar String ou
 * timestamp com hora. Enums (BloodType) o Room já converte para String sozinho.
 */
class Converters {

    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDay()
}
