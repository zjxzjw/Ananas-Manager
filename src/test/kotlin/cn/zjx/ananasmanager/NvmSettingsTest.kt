package cn.zjx.ananasmanager

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class NvmSettingsTest : BasePlatformTestCase() {

    fun testDefaultState() {
        val settings = NvmSettings.getInstance()
        assertNotNull(settings)
        assertEquals(NvmSettings.ExecutionMethod.TERMINAL, settings.getExecutionMethod())
    }

    fun testSetAndGetNvmPath() {
        val settings = NvmSettings.getInstance()
        val testPath = "/test/nvm/path"

        settings.setNvmPath(testPath)
        assertEquals(testPath, settings.getNvmPath())
    }

    fun testSetAndGetExecutionMethod() {
        val settings = NvmSettings.getInstance()

        settings.setExecutionMethod(NvmSettings.ExecutionMethod.PROCESS)
        assertEquals(NvmSettings.ExecutionMethod.PROCESS, settings.getExecutionMethod())

        settings.setExecutionMethod(NvmSettings.ExecutionMethod.TERMINAL)
        assertEquals(NvmSettings.ExecutionMethod.TERMINAL, settings.getExecutionMethod())
    }

    fun testStatePersistence() {
        val settings = NvmSettings.getInstance()
        val testPath = "/custom/nvm"
        val testMethod = NvmSettings.ExecutionMethod.PROCESS

        settings.setNvmPath(testPath)
        settings.setExecutionMethod(testMethod)

        val state = settings.state
        assertNotNull(state)
        assertEquals(testPath, state!!.nvmPath)
        assertEquals(testMethod, state.executionMethod)
    }

    fun testLoadState() {
        val settings = NvmSettings.getInstance()
        val state = NvmSettings.State(
            nvmPath = "/loaded/path",
            executionMethod = NvmSettings.ExecutionMethod.PROCESS
        )

        settings.loadState(state)
        assertEquals("/loaded/path", settings.getNvmPath())
        assertEquals(NvmSettings.ExecutionMethod.PROCESS, settings.getExecutionMethod())
    }
}
