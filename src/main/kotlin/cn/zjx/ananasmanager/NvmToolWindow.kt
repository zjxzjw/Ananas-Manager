package cn.zjx.ananasmanager

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import com.intellij.ui.components.JBPanel
import com.intellij.ui.components.JBLabel
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.JButton
import javax.swing.JPanel

class NvmToolWindowFactory : ToolWindowFactory {
    override fun shouldBeAvailable(project: Project) = true

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val nvmToolWindow = NvmToolWindow(project, toolWindow)
        val content = ContentFactory.getInstance().createContent(nvmToolWindow.getContent(), null, false)
        toolWindow.contentManager.addContent(content)
    }
}

class NvmToolWindow(private val project: Project, private val toolWindow: ToolWindow) {
    private val versionTree = NodeVersionTree(project)
    private val content = JBPanel<JBPanel<*>>(BorderLayout())

    init {
        setupUI()
    }

    private fun setupUI() {
        val toolbarPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val refreshButton = JButton(MyMessageBundle.message("action.refresh"))
        refreshButton.addActionListener { versionTree.refresh() }
        toolbarPanel.add(refreshButton)

        val statusPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val settings = NvmSettings.getInstance()
        val nvmPath = settings.getNvmPath()
        val pathLabelText = if (nvmPath.isNotEmpty()) {
            "${MyMessageBundle.message("toolwindow.nvm.path.label")} $nvmPath"
        } else {
            MyMessageBundle.message("toolwindow.nvm.path.not-configured")
        }
        val pathLabel = JBLabel(pathLabelText)
        statusPanel.add(pathLabel)

        val topPanel = JPanel(BorderLayout())
        topPanel.add(toolbarPanel, BorderLayout.WEST)
        topPanel.add(statusPanel, BorderLayout.EAST)

        content.add(topPanel, BorderLayout.NORTH)
        content.add(versionTree.getComponent(), BorderLayout.CENTER)
    }

    fun getContent(): JPanel = content
}
