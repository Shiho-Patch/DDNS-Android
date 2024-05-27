package xyz.philei.ddnsupdater.data.model

data class ProviderSettings (
    val id: Int,
    val name: String,
    val domain: String,
    val secret: String,
    val status: ProviderStatus
)