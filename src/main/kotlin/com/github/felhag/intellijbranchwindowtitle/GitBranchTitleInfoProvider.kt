package com.github.felhag.intellijbranchwindowtitle

import com.github.felhag.intellijbranchwindowtitle.settings.GitBranchTitleSettings
import com.github.felhag.intellijbranchwindowtitle.settings.GitBranchTitleSettingsListener
import com.intellij.openapi.Disposable
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.impl.TitleInfoProvider
import git4idea.repo.GitRepository
import git4idea.repo.GitRepositoryChangeListener

internal class GitBranchTitleInfoProvider : TitleInfoProvider {

    override val borderlessPrefix: String get() = " "
    override val borderlessSuffix: String get() = ""

    override fun isActive(project: Project): Boolean = isGitProject(project)

    override fun getValue(project: Project): String {
        val settings = GitBranchTitleSettings.getInstance(project)
        if (!settings.enabled) return project.name

        val branch = currentGitBranch(project) ?: return project.name
        return settings.format(branch)
    }

    override fun addUpdateListener(project: Project, disp: Disposable, value: (provider: TitleInfoProvider) -> Unit) {
        val connection = project.messageBus.connect(disp)
        connection.subscribe(
            GitRepository.GIT_REPO_CHANGE,
            GitRepositoryChangeListener { value(this) },
        )
        connection.subscribe(
            GitBranchTitleSettingsListener.TOPIC,
            GitBranchTitleSettingsListener { value(this) },
        )
    }
}
