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
    fun tunesDotNetForSixGbPocoM2Pro() {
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
}
