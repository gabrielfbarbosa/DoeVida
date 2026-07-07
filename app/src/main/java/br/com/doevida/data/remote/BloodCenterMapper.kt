package br.com.doevida.data.remote

import br.com.doevida.domain.model.BloodCenter

// DTO nunca atravessa para as camadas de cima: o mapper isola o app do formato
// (e das lacunas) da API do CNES. Testado em BloodCenterMapperTest.
fun EstablishmentDto.toDomain(): BloodCenter = BloodCenter(
    cnesCode = cnesCode,
    // Muitos registros do CNES não têm nome fantasia; a razão social é o fallback.
    name = tradeName?.takeIf { it.isNotBlank() } ?: corporateName.orEmpty(),
    address = listOfNotNull(
        street?.takeIf { it.isNotBlank() },
        number?.takeIf { it.isNotBlank() },
    ).joinToString(", "),
    neighborhood = neighborhood?.takeIf { it.isNotBlank() },
    phone = phone?.takeIf { it.isNotBlank() },
    openingHours = openingHours?.takeIf { it.isNotBlank() },
    latitude = latitude,
    longitude = longitude,
)
