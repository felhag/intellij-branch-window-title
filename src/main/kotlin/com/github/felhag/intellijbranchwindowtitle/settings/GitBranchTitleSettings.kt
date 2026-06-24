package com.github.felhag.intellijbranchwindowtitle.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.StoragePathMacros
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.util.messages.Topic

@Service(Service.Level.PROJECT)
@State(name = "BranchInWindowTitle", storages = [Storage(StoragePathMacros.WORKSPACE_FILE)])
internal class GitBranchTitleSettings : PersistentStateComponent<GitBranchTitleSettings.State> {

    data class State(
        var enabled: Boolean = true,
        var showBrackets: Boolean = false,
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    var enabled: Boolean
        get() = state.enabled
        set(value) {
            state.enabled = value
        }

    var showBrackets: Boolean
        get() = state.showBrackets
        set(value) {
            state.showBrackets = value
        }

    fun format(branch: String): String = if (showBrackets) "[$branch]" else branch

    companion object {
        fun getInstance(project: Project): GitBranchTitleSettings = project.service()
    }
}

/** Notified when a project's title settings change, so its window title can refresh immediately. */
internal fun interface GitBranchTitleSettingsListener {
    fun settingsChanged()

    companion object {
        val TOPIC: Topic<GitBranchTitleSettingsListener> =
            Topic.create("Branch in Window Title settings", GitBranchTitleSettingsListener::class.java)
    }
}
