package com.github.m1xaa.runconfigurationplugin

import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.SimpleConfigurationType
import com.intellij.icons.AllIcons
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NotNullLazyValue

class CustomExecutableRunConfigurationType: SimpleConfigurationType(
    ID,
    "Custom Executable",
    "Run custom executables",
    NotNullLazyValue.createValue { AllIcons.Nodes.Console }
) {
    override fun createTemplateConfiguration(project: Project): RunConfiguration {
        return CustomExecutableRunConfiguration(project, this, "Custom Executable")
    }

    override fun getOptionsClass(): Class<out BaseState?> {
        return CustomExecutableRunConfigurationOptions::class.java
    }


    companion object {
        const val ID = "CustomExecutableRunConfiguration"
    }
}