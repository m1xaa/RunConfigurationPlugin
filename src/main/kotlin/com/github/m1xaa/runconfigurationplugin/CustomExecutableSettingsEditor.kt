package com.github.m1xaa.runconfigurationplugin

import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.ComboBoxModel
import javax.swing.DefaultComboBoxModel
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JPanel

class CustomExecutableSettingsEditor :
    SettingsEditor<CustomExecutableRunConfiguration>() {

    private val typeModel: ComboBoxModel<ExecutableType> =
        DefaultComboBoxModel(ExecutableType.entries.toTypedArray())

    private val executableTypeCombo = JComboBox(typeModel)
    private val executablePathField = TextFieldWithBrowseButton()
    private val argumentsField = JBTextField()

    private val panel: JPanel = FormBuilder.createFormBuilder()
        .addLabeledComponent(JBLabel("Executable type:"), executableTypeCombo)
        .addLabeledComponent(JBLabel("Executable path:"), executablePathField)
        .addLabeledComponent(JBLabel("Arguments:"), argumentsField)
        .panel

    init {
        executablePathField.addActionListener {
            val descriptor = FileChooserDescriptorFactory.createSingleFileDescriptor()
            val file = FileChooser.chooseFile(descriptor, null, null)
            if (file != null) {
                executablePathField.text = file.path
            }
        }

        // Enable/disable path depending on type
        fun updateEnabledState() {
            val selected = executableTypeCombo.selectedItem as? ExecutableType ?: ExecutableType.RUSTC
            val isCustom = selected == ExecutableType.CUSTOM
            executablePathField.isEnabled = isCustom
        }

        executableTypeCombo.addActionListener { updateEnabledState() }
        updateEnabledState()
    }

    override fun createEditor(): JComponent = panel

    override fun resetEditorFrom(configuration: CustomExecutableRunConfiguration) {
        val execType = configuration.getExecutableType()

        executableTypeCombo.selectedItem = execType
        executablePathField.text = configuration.getExecutablePath().orEmpty()
        argumentsField.text = configuration.getArguments().orEmpty()

        // refresh enabled state after loading
        val isCustom = execType == ExecutableType.CUSTOM.name
        executablePathField.isEnabled = isCustom
    }

    override fun applyEditorTo(configuration: CustomExecutableRunConfiguration) {

        val type = executableTypeCombo.selectedItem as? ExecutableType ?: ExecutableType.RUSTC
        configuration.setExecutableType(type.name)
        configuration.setArguments(argumentsField.text)
        configuration.setExecutablePath(executablePathField.text)
    }
}
