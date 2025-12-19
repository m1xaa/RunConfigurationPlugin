package com.github.m1xaa.runconfigurationplugin

import com.intellij.execution.configurations.RunConfigurationOptions
import com.intellij.execution.configurations.RunConfigurationOptions.*
import com.intellij.openapi.components.StoredProperty

class CustomExecutableRunConfigurationOptions : RunConfigurationOptions() {

    var executableType: String? by string(ExecutableType.RUSTC.name)
    var executablePath: String? by string("")
    var arguments: String? by string("")
}