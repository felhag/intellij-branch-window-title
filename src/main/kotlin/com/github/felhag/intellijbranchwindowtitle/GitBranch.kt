package com.github.felhag.intellijbranchwindowtitle

import com.github.felhag.intellijbranchwindowtitle.settings.GitBranchTitleSettings
import com.intellij.openapi.project.Project
import git4idea.repo.GitRepositoryManager
import java.io.File

/**
 * The current Git branch for [project], or `null` when the project is not under Git or the branch
 * cannot be determined (no repository loaded yet, detached HEAD with no name, etc.).
 */
internal fun currentGitBranch(project: Project): String? {
    val repositories = GitRepositoryManager.getInstance(project).repositories
    if (repositories.isEmpty()) return null

    // A single repository is the obvious choice; with several, prefer the one rooted at the
    // project base path and otherwise fall back to the first one.
    val repository = repositories.singleOrNull()
        ?: repositories.firstOrNull { it.root.path == project.basePath }
        ?: repositories.first()

    return repository.currentBranchName?.takeIf { it.isNotBlank() }
}

/**
 * Whether [project] is a Git working copy, decided synchronously from the presence of a `.git`
 * entry at the project root. Unlike [currentGitBranch], this is reliable the instant the project
 * opens - before git4idea has finished loading its repositories - so the window title can drop the
 * project name immediately instead of briefly flashing "project [branch]" at startup.
 */
internal fun isGitProject(project: Project): Boolean {
    if (currentGitBranch(project) != null) return true
    val basePath = project.basePath ?: return false
    return File(basePath, ".git").exists()
}

/**
 * Whether the plugin authors the window title for [project] - true only when it is enabled for a Git
 * working copy. Decided synchronously (via [isGitProject]) so the project name can be dropped the
 * instant the project opens, without flashing "project [branch]" while git4idea loads. When the
 * plugin is disabled the project name is kept and the title-info provider stays inactive, so the
 * title falls back to IntelliJ's default "project - file".
 */
internal fun branchTitleEnabled(project: Project): Boolean =
    GitBranchTitleSettings.getInstance(project).enabled && isGitProject(project)

/**
 * Whether the branch becomes the leading part of the window title for [project], i.e. the plugin is
 * enabled and a branch is known. When this holds, [GitBranchTitleInfoProvider] authors the whole
 * post-project portion of the title (branch, then the open file) and [BranchFrameTitleBuilder]
 * suppresses the platform's own file part - otherwise the file part, which the platform always
 * places ahead of title-info providers, would push the branch to the end of the title.
 */
internal fun branchLeadsTitle(project: Project): Boolean =
    GitBranchTitleSettings.getInstance(project).enabled && currentGitBranch(project) != null
