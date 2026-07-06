package br.com.doevida.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import br.com.doevida.domain.model.BloodType
import br.com.doevida.domain.model.Sex
import java.time.LocalDate

@Entity(tableName = "donations")
data class Donation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val donorName: String,
    val sex: Sex,
    val bloodType: BloodType,
    val donationDate: LocalDate,
)
