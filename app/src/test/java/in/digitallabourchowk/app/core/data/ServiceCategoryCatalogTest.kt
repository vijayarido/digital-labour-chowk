package `in`.digitallabourchowk.app.core.data

import `in`.digitallabourchowk.app.core.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceCategoryCatalogTest {
    @Test
    fun catalogueContainsAtLeast64UniqueStableCategories() {
        val categories = ServiceCategoryCatalog.all
        assertTrue("Expected at least 64 categories", categories.size >= 64)
        assertEquals("Category IDs must be unique", categories.size, categories.map { it.id }.toSet().size)
        assertTrue("Every category needs a group", categories.all { it.groupId.isNotBlank() })
    }

    @Test
    fun catalogueSupportsLocalizedSearch() {
        assertTrue(ServiceCategoryCatalog.search("electrician", AppLanguage.ENGLISH).any { it.id == "electrician" })
        assertTrue(ServiceCategoryCatalog.search("ઇલેક્ટ્રિશિયન", AppLanguage.GUJARATI).any { it.id == "electrician" })
        assertTrue(ServiceCategoryCatalog.search("इलेक्ट्रीशियन", AppLanguage.HINDI).any { it.id == "electrician" })
    }

    @Test
    fun everyCategoryHasThreeLocalizedNames() {
        ServiceCategoryCatalog.all.forEach { category ->
            assertTrue(category.nameHi.isNotBlank())
            assertTrue(category.nameGu.isNotBlank())
            assertTrue(category.nameEn.isNotBlank())
        }
    }
}
