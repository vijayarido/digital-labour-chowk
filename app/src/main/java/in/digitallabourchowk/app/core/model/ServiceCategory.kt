package `in`.digitallabourchowk.app.core.model

enum class AppLanguage { HINDI, GUJARATI, ENGLISH }

data class ServiceCategory(
    val id: String,
    val groupId: String,
    val nameHi: String,
    val nameGu: String,
    val nameEn: String
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.HINDI -> nameHi
        AppLanguage.GUJARATI -> nameGu
        AppLanguage.ENGLISH -> nameEn
    }
}
