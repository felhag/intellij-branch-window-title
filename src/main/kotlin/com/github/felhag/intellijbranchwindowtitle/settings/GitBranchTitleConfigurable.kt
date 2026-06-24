package com.github.felhag.intellijbranchwindowtitle.settings

import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.dsl.builder.Cell
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.builder.selected

internal class GitBranchTitleConfigurable(private val project: Project) : BoundConfigurable("Branch in Window Title") {
    override fun createPanel(): DialogPanel {
        val settings = GitBranchTitleSettings.getInstance(project)
        return panel {
            lateinit var enabled: Cell<JBCheckBox>
            row {
                enabled = checkBox("Show the current Git branch in the window title")
                    .bindSelected(settings::enabled)
            }
            indent {
                row {
                    checkBox("Surround the branch name with brackets, e.g. \"[main]\"")
                        .bindSelected(settings::showBrackets)
                        .enabledIf(enabled.selected)
                }
            }
        }
    }

    override fun apply() {
        super.apply()
        // Refresh this project's window title so the change takes effect immediately.
        project.messageBus.syncPublisher(GitBranchTitleSettingsListener.TOPIC).settingsChanged()
    }
}
