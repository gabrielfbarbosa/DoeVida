package br.com.doevida.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BloodCenterMapperTest {

    private val fullDto = EstablishmentDto(
        cnesCode = 9978550,
        corporateName = "SAO LUCAS HEMOTERAPIA E HEMATOLOGIA LTDA",
        tradeName = "HEMOCENTRO SAO LUCAS",
        street = "RUA ITATIARA",
        number = "153",
        neighborhood = "HIGIENOPOLIS",
        phone = "36606000",
        openingHours = "ATENDIMENTO CONTINUO DE 24 HORAS/DIA",
        latitude = -23.5454637,
        longitude = -46.6635157,
    )

    @Test
    fun `given trade name present when mapping then it becomes the display name`() {
        val result = fullDto.toDomain()

        assertEquals("HEMOCENTRO SAO LUCAS", result.name)
    }

    @Test
    fun `given missing trade name when mapping then corporate name is the fallback`() {
        val dto = fullDto.copy(tradeName = null)

        val result = dto.toDomain()

        assertEquals("SAO LUCAS HEMOTERAPIA E HEMATOLOGIA LTDA", result.name)
    }

    @Test
    fun `given blank trade name when mapping then corporate name is the fallback`() {
        val dto = fullDto.copy(tradeName = "  ")

        val result = dto.toDomain()

        assertEquals("SAO LUCAS HEMOTERAPIA E HEMATOLOGIA LTDA", result.name)
    }

    @Test
    fun `given street and number when mapping then address joins them with comma`() {
        val result = fullDto.toDomain()

        assertEquals("RUA ITATIARA, 153", result.address)
    }

    @Test
    fun `given missing number when mapping then address is the street alone`() {
        val dto = fullDto.copy(number = null)

        val result = dto.toDomain()

        assertEquals("RUA ITATIARA", result.address)
    }

    @Test
    fun `given blank optional fields when mapping then they become null`() {
        val dto = fullDto.copy(phone = "", neighborhood = " ", openingHours = null)

        val result = dto.toDomain()

        assertNull(result.phone)
        assertNull(result.neighborhood)
        assertNull(result.openingHours)
    }
}
