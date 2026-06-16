package cn.zjx.ananasmanager

import com.intellij.icons.AllIcons
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.*

class NodeVersionTree(private val project: Project) {
    private val listModel = DefaultListModel<String>()
    private val versionList = JBList(listModel)
    private val panel = JPanel(BorderLayout())
    private val nvmService = NvmService.getInstance(project)

    init {
        setupUI()
        loadVersions()
    }

    private fun setupUI() {
        versionList.cellRenderer = VersionCellRenderer()
        versionList.selectionMode = ListSelectionModel.SINGLE_SELECTION

        versionList.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                if (e.clickCount == 2) {
                    val selectedVersion = versionList.selectedValue
                    if (selectedVersion != null) {
                        switchVersion(selectedVersion)
                    }
                }
            }
        })

        val scrollPane = JBScrollPane(versionList)
        panel.add(scrollPane, BorderLayout.CENTER)
    }

    private fun loadVersions() {
        listModel.clear()
        val versions = nvmService.getNodeVersions()
        versions.forEach { listModel.addElement(it) }
    }

    private fun switchVersion(version: String) {
        nvmService.switchVersion(version)
    }

    fun refresh() {
        loadVersions()
    }

    fun getComponent(): JComponent = panel

    private class VersionCellRenderer : DefaultListCellRenderer() {
        override fun getListCellRendererComponent(
            list: JList<*>?,
            value: Any?,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean
        ): java.awt.Component {
            val component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
            if (value is String) {
                text = value
                icon = AllIcons.Nodes.Library
            }
            return component
        }
    }
}
