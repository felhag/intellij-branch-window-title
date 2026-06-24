package com.github.felhag.intellijbranchwindowtitle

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
