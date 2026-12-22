package com.alexandria.chalk

import org.junit.Assert.*
import org.junit.Test
import java.net.URLDecoder

class AustinAreaTest {
    @Test fun pinsFitTheMap() {
        AustinArea.values().forEach {
            assertTrue(it.x in 0.05f..0.95f && it.y in 0.05f..0.95f)
        }
    }

    @Test fun directionsEncodeTheExactLandmarkWithoutAnOrigin() {
        AustinArea.values().forEach {
            val prefix = "https://www.google.com/maps/dir/?api=1&destination="
            assertTrue(it.directionsUrl.startsWith(prefix))
            val destination = it.directionsUrl.removePrefix(prefix)
            assertFalse(destination.contains('&'))
            assertEquals("${it.landmark}, Austin, TX", URLDecoder.decode(destination, "UTF-8"))
        }
    }
}
