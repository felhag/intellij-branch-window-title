package com.github.felhag.intellijbranchwindowtitle

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.impl.PlatformFrameTitleBuilder

/**
 * Removes the project (repository) name from the window title for Git projects, leaving
 * [GitBranchTitleInfoProvider] as the sole author of the title. Without this the title would read
 * "repository main"; with it, it reads just "main".
 *
 * Projects that are not under Git are left untouched and keep their normal title.
 *
 * Registered as an override of the platform's [PlatformFrameTitleBuilder] application service. The
 * base project title is cached by the platform, so we decide based on [isGitProject] (a synchronous
 * `.git` check) rather than the asynchronously-loaded git4idea branch, to avoid the project name
 * lingering until the first repository update.
 */
internal class BranchFrameTitleBuilder : PlatformFrameTitleBuilder() {

    override fun getProjectTitle(project: Project): String {
        return if (isGitProject(project)) "" else super.getProjectTitle(project)
    }
}
