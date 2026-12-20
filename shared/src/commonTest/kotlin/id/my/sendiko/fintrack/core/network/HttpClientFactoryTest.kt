package id.my.sendiko.fintrack.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HttpClientFactoryTest {

    @Test
    fun resolveProfilePhotoUrl_returnsNullForNullOrBlank() {
        assertNull(HttpClientFactory.resolveProfilePhotoUrl(null))
        assertNull(HttpClientFactory.resolveProfilePhotoUrl(""))
        assertNull(HttpClientFactory.resolveProfilePhotoUrl("   "))
    }

    @Test
    fun resolveProfilePhotoUrl_resolvesRelativePathsAgainstOrigin() {
        assertEquals(
            "https://fintrack.sendiko.dev/uploads/avatars/abc.png",
            HttpClientFactory.resolveProfilePhotoUrl("/uploads/avatars/abc.png"),
        )
        assertEquals(
            "https://fintrack.sendiko.dev/uploads/avatars/abc.png",
            HttpClientFactory.resolveProfilePhotoUrl("uploads/avatars/abc.png"),
        )
    }

    @Test
    fun resolveProfilePhotoUrl_preservesAbsoluteUrlsAndTrimsWhitespace() {
        assertEquals(
            "https://lh3.googleusercontent.com/a/photo",
            HttpClientFactory.resolveProfilePhotoUrl("  https://lh3.googleusercontent.com/a/photo  "),
        )
        assertEquals(
            "http://example.com/avatar.jpg",
            HttpClientFactory.resolveProfilePhotoUrl("http://example.com/avatar.jpg"),
        )
    }
}
