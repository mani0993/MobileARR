package dev.mobilearr.app

import dev.mobilearr.app.model.RuntimeKind
import dev.mobilearr.app.runtime.RuntimeManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RuntimeManifestTest {

    @Test
    fun parsesValidManifestJson() {
        val json = """
            {
              "packs": [
                {
                  "id": "dotnet10",
                  "name": ".NET 10",
                  "version": "10.0.16",
                  "kind": "CORE_RUNTIME",
                  "archiveFormat": "tar.xz",
                  "url": "https://example.com/dotnet10.tar.xz",
                  "sha256": "ABCDEF",
                  "sizeBytes": 12345,
                  "anchorFile": "shared/Microsoft.NETCore.App"
                }
              ]
            }
        """.trimIndent()

        val packs = RuntimeManifest.parseJson(json)
        assertEquals(1, packs.size)
        val p = packs[0]
        assertEquals("dotnet10", p.id)
        assertEquals(RuntimeKind.CORE_RUNTIME, p.kind)
        assertEquals("abcdef", p.sha256)
        assertEquals(12345L, p.sizeBytes)
    }

    @Test
    fun defaultCatalogExcludesSeerr() {
        val ids = RuntimeManifest.defaultCatalog().map { it.id }
        assertFalse(ids.contains("seerr"))
        assertEquals(7, ids.size)
    }
}
