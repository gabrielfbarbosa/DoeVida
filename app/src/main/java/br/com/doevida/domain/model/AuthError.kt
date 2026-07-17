package br.com.doevida.domain.model

/**
 * Vocabulário neutro de falhas de autenticação: o domínio não conhece as
 * exceções do Firebase — a camada data traduz para cá, e a UI traduz para
 * mensagem em strings.xml.
 */
enum class AuthError {
    INVALID_CREDENTIALS,
    EMAIL_ALREADY_IN_USE,
    WEAK_PASSWORD,
    GENERIC,
}

class AuthException(val error: AuthError) : Exception(error.name)
