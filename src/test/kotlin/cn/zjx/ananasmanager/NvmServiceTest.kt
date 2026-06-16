package cn.zjx.ananasmanager

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.io.File

class NvmServiceTest : BasePlatformTestCase() {

    private lateinit var tempDir: File

    override fun setUp() {
        super.setUp()
        tempDir = createTempDirectory()
        val settings = NvmSettings.getInstance()
        settings.setNvmPath("")
    }

    override fun tearDown() {
        tempDir.deleteRecursively()
        super.tearDown()
    }

    fun testGetNodeVersionsWithEmptyPath() {
        val settings = NvmSettings.getInstance()
        settings.setNvmPath("")

        val service = NvmService.getInstance(project)
        val versions = service.getNodeVersions()
        // When path is empty, auto-detection occurs - versions may or may not be found
        // depending on whether NVM is installed on the system
        assertNotNull(versions)
    }

    fun testGetNodeVersionsWithInvalidPath() {
        val settings = NvmSettings.getInstance()
        settings.setNvmPath("/nonexistent/path")

        val service = NvmService.getInstance(project)
        val versions = service.getNodeVersions()
        assertTrue(versions.isEmpty())
    }

    fun testGetNodeVersionsWithMockVersions() {
        createMockVersion("v20.10.0")
        createMockVersion("v18.17.0")
        createMockVersion("v16.20.0")
        createMockVersion("v22.1.0")

        val settings = NvmSettings.getInstance()
        settings.setNvmPath(tempDir.absolutePath)

        val service = NvmService.getInstance(project)
        val versions = service.getNodeVersions()

        assertEquals(4, versions.size)
        assertEquals("v22.1.0", versions[0])
        assertEquals("v20.10.0", versions[1])
        assertEquals("v18.17.0", versions[2])
        assertEquals("v16.20.0", versions[3])
    }

    fun testGetNodeVersionsIgnoresFiles() {
        createMockVersion("v20.10.0")
        File(tempDir, "not-a-version").mkdir()
        File(tempDir, "readme.txt").createNewFile()

        val settings = NvmSettings.getInstance()
        settings.setNvmPath(tempDir.absolutePath)

        val service = NvmService.getInstance(project)
        val versions = service.getNodeVersions()

        assertEquals(1, versions.size)
        assertEquals("v20.10.0", versions[0])
    }

    fun testGetNodeVersionsSortOrder() {
        createMockVersion("v10.0.0")
        createMockVersion("v20.0.0")
        createMockVersion("v15.0.0")
        createMockVersion("v8.0.0")

        val settings = NvmSettings.getInstance()
        settings.setNvmPath(tempDir.absolutePath)

        val service = NvmService.getInstance(project)
        val versions = service.getNodeVersions()

        assertEquals(4, versions.size)
        assertEquals("v20.0.0", versions[0])
        assertEquals("v15.0.0", versions[1])
        assertEquals("v10.0.0", versions[2])
        assertEquals("v8.0.0", versions[3])
    }

    private fun createTempDirectory(): File {
        val temp = File(System.getProperty("java.io.tmpdir"), "nvm-test-${System.currentTimeMillis()}")
        temp.mkdirs()
        return temp
    }

    private fun createMockVersion(version: String) {
        File(tempDir, version).mkdir()
    }
}
