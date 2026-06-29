package com.github.felhag.intellijbranchwindowtitle

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.impl.PlatformFrameTitleBuilder

/**
 * Removes the project (repository) name from the window title for Git projects, leaving
 * [GitBranchTitleInfoProvider] as the sole author of the title. Without this the title would read
 * "repository main"; with it, it reads just "main".
 *
 * Projects that are not under Git, and Git projects with the plugin disabled, are left untouched and
 * keep their normal title.
 *
 * Registered as an override of the platform's [PlatformFrameTitleBuilder] application service. The
 * base project title is cached by the platform, so we decide based on [branchTitleEnabled] (a
 * synchronous `.git` plus settings check) rather than the asynchronously-loaded git4idea branch, to
 * avoid the project name lingering until the first repository update.
 */
internal class BranchFrameTitleBuilder : PlatformFrameTitleBuilder() {

    override fun getProjectTitle(project: Project): String {
        return if (branchTitleEnabled(project)) "" else super.getProjectTitle(project)
    }

    /**
     * Suppresses the platform's file part of the title when the branch leads, because the platform
     * always places the file part ahead of title-info providers - so leaving it in would render the
     * branch after the file name. [GitBranchTitleInfoProvider] re-adds the file name itself, after
     * the branch. Non-Git projects, and Git projects with the plugin off, keep the normal file part.
     */
    override suspend fun getFileTitleAsync(project: Project, file: VirtualFile): String {
        return if (branchLeadsTitle(project)) "" else super.getFileTitleAsync(project, file)
    }
}
