package cn.zjx.ananasmanager

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import java.awt.BorderLayout
import javax.swing.*

class NvmConfigurable : Configurable {
    private var settingsPanel: JPanel? = null
    private val nvmPathField = JBTextField()
    private val executionMethodCombo = ComboBox(NvmSettings.ExecutionMethod.entries.toTypedArray())

    override fun getDisplayName(): String = MyMessageBundle.message("configurable.displayName.Ananas Manager")

    override fun createComponent(): JComponent {
        if (settingsPanel == null) {
            settingsPanel = FormBuilder.createFormBuilder()
                .addLabeledComponent(JBLabel(MyMessageBundle.message("settings.nvm.path")), nvmPathField, 1, false)
                .addLabeledComponent(JBLabel(MyMessageBundle.message("settings.execution.method")), executionMethodCombo, 1, false)
                .addComponentFillVertically(JPanel(), 0)
                .panel
        }
        return settingsPanel!!
    }

    override fun isModified(): Boolean {
        val settings = NvmSettings.getInstance()
        return nvmPathField.text != settings.getNvmPath() ||
                executionMethodCombo.selectedItem != settings.getExecutionMethod()
    }

    override fun apply() {
        val settings = NvmSettings.getInstance()
        settings.setNvmPath(nvmPathField.text)
        settings.setExecutionMethod(executionMethodCombo.selectedItem as NvmSettings.ExecutionMethod)
    }

    override fun reset() {
        val settings = NvmSettings.getInstance()
        nvmPathField.text = settings.getNvmPath()
        executionMethodCombo.selectedItem = settings.getExecutionMethod()
    }

    override fun disposeUIResources() {
        settingsPanel = null
    }
}
