package br.com.doevida.domain.model

/**
 * Vocabulário de negócio compartilhado entre camadas. Vive no domain (Kotlin puro)
 * desde já, mesmo que a camada formal só chegue na Fase 4: tipo sanguíneo é conceito
 * do domínio, não detalhe de banco nem de UI.
 */
enum class BloodType(val label: String) {
    A_POSITIVE("A+"),
    A_NEGATIVE("A-"),
    B_POSITIVE("B+"),
    B_NEGATIVE("B-"),
    AB_POSITIVE("AB+"),
    AB_NEGATIVE("AB-"),
    O_POSITIVE("O+"),
    O_NEGATIVE("O-"),
}
