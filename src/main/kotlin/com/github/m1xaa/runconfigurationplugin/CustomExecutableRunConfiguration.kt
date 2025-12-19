package com.github.m1xaa.runconfigurationplugin

import com.intellij.execution.DefaultExecutionResult
import com.intellij.execution.ExecutionException
import com.intellij.execution.ExecutionResult
import com.intellij.execution.Executor
import com.intellij.execution.configurations.*
import com.intellij.execution.filters.TextConsoleBuilderFactory
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessAdapter
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.execution.runners.ProgramRunner
import com.intellij.execution.ui.ConsoleViewContentType
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import com.intellij.util.execution.ParametersListUtil
import java.io.File

class CustomExecutableRunConfiguration(
    project: Project,
    factory: ConfigurationFactory,
    name: String
) : RunConfigurationBase<CustomExecutableRunConfigurationOptions>(
    project,
    factory,
    name
) {

    override fun getOptions(): CustomExecutableRunConfigurationOptions {
        return super.getOptions() as CustomExecutableRunConfigurationOptions
    }

    fun getExecutableType(): String? {
        return options.executableType
    }

    fun setExecutableType(type: String?) {
        options.executableType = type
    }

    fun getExecutablePath(): String? {
        return options.executablePath
    }

    fun setExecutablePath(path: String?) {
        options.executablePath = path
    }

    fun getArguments(): String? {
        return options.arguments
    }

    fun setArguments(args: String?) {
        options.arguments = args
    }

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> {
        return CustomExecutableSettingsEditor()
    }

    override fun getState(
        executor: Executor,
        environment: ExecutionEnvironment
    ): RunProfileState {

        return object : CommandLineState(environment) {

            init {
                consoleBuilder = TextConsoleBuilderFactory.getInstance()
                    .createBuilder(project)
            }

            override fun startProcess(): ProcessHandler {
                val command = buildCommand(options)

                if (command.isEmpty()) {
                    throw ExecutionException("Executable command is empty")
                }

                val commandLine = GeneralCommandLine(command)
                    .withWorkDirectory(project.basePath)
                val processHandler =  OSProcessHandler(commandLine)
                ProcessTerminatedListener.attach(processHandler)

                return processHandler
            }
        }
    }


    private fun buildCommand(
        options: CustomExecutableRunConfigurationOptions
    ): List<String> {

        val type = runCatching {
            ExecutableType.valueOf(options.executableType ?: "")
        }.getOrDefault(ExecutableType.RUSTC)

        val executable = when (type) {
            ExecutableType.RUSTC -> "rustc"
            ExecutableType.CARGO -> "cargo"
            ExecutableType.CUSTOM -> {
                val path = options.executablePath
                    ?.takeIf { it.isNotBlank() }
                    ?: return emptyList()

                File(path).absolutePath
            }
        }

        val arguments = ParametersListUtil.parse(
            options.arguments.orEmpty()
        )

        return listOf(executable) + arguments
    }

}

