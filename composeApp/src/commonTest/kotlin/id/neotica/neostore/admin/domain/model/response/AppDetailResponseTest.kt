package id.neotica.neostore.admin.domain.model.response

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppDetailResponseTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun parsesWhenDescriptionIsMissing() {
        val raw = """{"id":"1","package_name":"com.example","title":"App","category":"","created_at":1}"""
        val parsed = json.decodeFromString<AppDetailResponse>(raw)
        assertNull(parsed.description)
    }

    @Test
    fun parsesWhenDescriptionIsNull() {
        val raw = """{"id":"1","package_name":"com.example","title":"App","description":null,"category":"","created_at":1}"""
        val parsed = json.decodeFromString<AppDetailResponse>(raw)
        assertNull(parsed.description)
    }

    @Test
    fun parsesDescriptionString() {
        val raw = """{"id":"1","package_name":"com.example","title":"App","description":"Hello","category":"","created_at":1}"""
        val parsed = json.decodeFromString<AppDetailResponse>(raw)
        assertEquals("Hello", parsed.description)
    }
}
