package com.zedin.jarvisterminal

import java.io.File

class SandboxGuard(private val sandboxRootPath: String) {

    fun isPathSafe(currentDir: File, targetPath: String, sandboxRoot: File): Boolean {
        return try {
            val targetFile = File(currentDir, targetPath).canonicalFile
            targetFile.absolutePath.startsWith(sandboxRoot.absolutePath)
        } catch (e: Exception) {
            false
        }
    }

    fun getSandboxRoot(aktifOturum: TerminalOturumu): File {
        val systemRoot = File(sandboxRootPath)
        return if (systemRoot.exists()) systemRoot else aktifOturum.aktifDizin
    }

    fun verifyArgumentsSafety(argumanlar: List<String>, currentDir: File, sandboxRoot: File): Boolean {
        for (arg in argumanlar) {
            if (arg.contains("/") || arg.contains("..")) {
                if (!isPathSafe(currentDir, arg, sandboxRoot)) {
                    return false
                }
            }
        }
        return true
    }
}
