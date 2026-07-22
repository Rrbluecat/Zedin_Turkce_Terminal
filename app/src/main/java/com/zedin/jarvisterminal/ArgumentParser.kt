package com.zedin.jarvisterminal

import java.util.regex.Pattern

object ArgumentParser {
    fun parseArguments(girdi: String): List<String> {
        val list = mutableListOf<String>()
        val regex = Regex("[^\\s\"']+|\"([^\"]*)\"|'([^']*)'")
        val matcher = regex.toPattern().matcher(girdi)
        while (matcher.find()) {
            when {
                matcher.group(1) != null -> list.add(matcher.group(1))
                matcher.group(2) != null -> list.add(matcher.group(2))
                else -> list.add(matcher.group())
            }
        }
        return list
    }
}
