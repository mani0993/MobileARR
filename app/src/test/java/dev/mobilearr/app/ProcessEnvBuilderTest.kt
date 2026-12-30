package dev.mobilearr.app

import dev.mobilearr.app.core.ProcessEnvBuilder
import dev.mobilearr.app.model.ServiceId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProcessEnvBuilderTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun tunesDotNetForSixGbDevices() {
        val env = ProcessEnvBuilder.build(
            service = ServiceId.SONARR,
            port = 8989,
            totalRamMb = 5800L,
            lowMemoryMode = false,
            nativeLibDir = tempFolder.newFolder("native"),
            dotNetRuntimeDir = tempFolder.newFolder("dotnet"),
            configDir = tempFolder.newFolder("cfg"),
            cacheDir = tempFolder.newFolder("cache"),
            tmpDir = tempFolder.newFolder("tmp"),
            resolvConf = tempFolder.newFile("resolv.conf"),
            caBundle = tempFolder.newFile("cacert.pem"),
            ffmpegDir = null,
            bindLan = true,
            dnsServers = listOf("1.1.1.1", "8.8.8.8"),
        )
        assertEquals("0", env["DOTNET_gcServer"])
        assertEquals("7", env["DOTNET_GCConserveMemory"])
        assertEquals("4", env["DOTNET_ThreadPool_ForceMaxWorkerThreads"])
        assertEquals("http://0.0.0.0:8989", env["ASPNETCORE_URLS"])
        assertEquals("1.1.1.1,8.8.8.8", env["MOBILEARR_DNS_SERVERS"])
    }

    @Test
    fun transmissionOmitsDotNetEnvVars() {
        val env = ProcessEnvBuilder.build(
            service = ServiceId.TRANSMISSION,
            port = 9091,
            totalRamMb = 12000L,
            lowMemoryMode = false,
            nativeLibDir = tempFolder.newFolder("native2"),
            dotNetRuntimeDir = tempFolder.newFolder("dotnet2"),
            configDir = tempFolder.newFolder("cfg2"),
            cacheDir = tempFolder.newFolder("cache2"),
            tmpDir = tempFolder.newFolder("tmp2"),
            resolvConf = tempFolder.newFile("resolv2.conf"),
            caBundle = tempFolder.newFile("cacert2.pem"),
            ffmpegDir = null,
            bindLan = false,
        )
        assertNull(env["DOTNET_ROOT"])
        assertEquals("127.0.0.1", env["MOBILEARR_BIND_HOST"])
    }

    @Test
    fun jellyfinWiresFfprobeAndShimWhenPresent() {
        val nativeDir = tempFolder.newFolder("native_jf")
        val shim = java.io.File(nativeDir, "libmobilearr_shim.so").apply { writeText("") }
        val ffprobe = java.io.File(nativeDir, "libffprobe.so").apply { writeText("") }
        val env = ProcessEnvBuilder.build(
            service = ServiceId.JELLYFIN,
            port = 8096,
            totalRamMb = 5800L,
            lowMemoryMode = false,
            nativeLibDir = nativeDir,
            dotNetRuntimeDir = tempFolder.newFolder("dotnet_jf"),
            configDir = tempFolder.newFolder("cfg_jf"),
            cacheDir = tempFolder.newFolder("cache_jf"),
            tmpDir = tempFolder.newFolder("tmp_jf"),
            resolvConf = tempFolder.newFile("resolv_jf.conf"),
            caBundle = tempFolder.newFile("cacert_jf.pem"),
            ffmpegDir = null,
            bindLan = true,
        )
        assertEquals(shim.absolutePath, env["LD_PRELOAD"])
        assertEquals(ffprobe.absolutePath, env["MOBILEARR_FFPROBE"])

        val sonarrEnv = ProcessEnvBuilder.build(
            service = ServiceId.SONARR,
            port = 8989,
            totalRamMb = 5800L,
            lowMemoryMode = false,
            nativeLibDir = nativeDir,
            dotNetRuntimeDir = tempFolder.newFolder("dotnet_sr"),
            configDir = tempFolder.newFolder("cfg_sr"),
            cacheDir = tempFolder.newFolder("cache_sr"),
            tmpDir = tempFolder.newFolder("tmp_sr"),
            resolvConf = tempFolder.newFile("resolv_sr.conf"),
            caBundle = tempFolder.newFile("cacert_sr.pem"),
            ffmpegDir = null,
            bindLan = true,
        )
        assertEquals(shim.absolutePath, sonarrEnv["LD_PRELOAD"])
        assertEquals(ffprobe.absolutePath, sonarrEnv["MOBILEARR_FFPROBE"])
    }
}
