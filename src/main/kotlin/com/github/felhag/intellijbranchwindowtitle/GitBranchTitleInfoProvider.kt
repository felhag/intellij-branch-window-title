package com.github.felhag.intellijbranchwindowtitle

import com.github.felhag.intellijbranchwindowtitle.settings.GitBranchTitleSettings
import com.github.felhag.intellijbranchwindowtitle.settings.GitBranchTitleSettingsListener
import com.intellij.openapi.Disposable
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.impl.TitleInfoProvider
import git4idea.repo.GitRepository
import git4idea.repo.GitRepositoryChangeListener

internal class GitBranchTitleInfoProvider : TitleInfoProvider {

    override val borderlessPrefix: String get() = " "
    override val borderlessSuffix: String get() = ""

    override fun isActive(project: Project): Boolean = branchTitleEnabled(project)

    override fun getValue(project: Project): String {
        val branch = currentGitBranch(project) ?: return project.name
        val title = GitBranchTitleSettings.getInstance(project).format(branch)
        val fileName = openFileName(project) ?: return title
        return "$title - $fileName"
    }

    override fun addUpdateListener(project: Project, disp: Disposable, value: (provider: TitleInfoProvider) -> Unit) {
        val refresh = {
            value(this)
            TitleInfoProvider.fireConfigurationChanged()
        }
        val connection = project.messageBus.connect(disp)
        connection.subscribe(
            GitRepository.GIT_REPO_CHANGE,
            GitRepositoryChangeListener { refresh() },
        )
        connection.subscribe(
            GitBranchTitleSettingsListener.TOPIC,
            GitBranchTitleSettingsListener { refresh() },
        )
    }

    /** The name of the file shown in the active editor, or `null` when no file is open. */
    private fun openFileName(project: Project): String? {
        val manager = FileEditorManager.getInstance(project) ?: return null
        val file = manager.selectedEditor?.file ?: manager.selectedFiles.firstOrNull()
        return file?.presentableName
    }
}
