package dev.mobilearr.app

import dev.mobilearr.app.model.ServiceGroup
import dev.mobilearr.app.model.ServiceId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServiceGroupTest {

    @Test
    fun segregatesJellyfinFromArrStack() {
        assertEquals(
            listOf(ServiceId.JELLYFIN),
            ServiceId.inGroup(ServiceGroup.MEDIA),
        )
        assertEquals(
            listOf(
                ServiceId.SONARR,
                ServiceId.RADARR,
                ServiceId.PROWLARR,
                ServiceId.TRANSMISSION,
            ),
            ServiceId.inGroup(ServiceGroup.ARR),
        )
    }

    @Test
    fun parsesGroupIdsSafely() {
        assertEquals(ServiceGroup.MEDIA, ServiceGroup.fromId("media"))
        assertEquals(ServiceGroup.ARR, ServiceGroup.fromId("arr"))
        assertNull(ServiceGroup.fromId("unknown"))
        assertNull(ServiceGroup.fromId(null))
    }
}
