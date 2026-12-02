package com.example.data

import com.example.model.KeyboardLanguage

object LanguageRegistry {

    val allLanguages: List<KeyboardLanguage> =
        LanguageLayoutsPart1.languages + LanguageLayoutsPart2.languages

    private val byCode: Map<String, KeyboardLanguage> = allLanguages.associateBy { it.code }

    fun getByCode(code: String): KeyboardLanguage =
        byCode[code] ?: allLanguages.first()

    fun getEnabledLanguages(enabledCodes: List<String>): List<KeyboardLanguage> {
        val matched = enabledCodes.mapNotNull { byCode[it] }
        return matched.ifEmpty { listOf(allLanguages.first()) }
    }

    fun nextLanguage(currentCode: String, enabledCodes: List<String>): KeyboardLanguage {
        val list = getEnabledLanguages(enabledCodes)
        val idx = list.indexOfFirst { it.code == currentCode }
        return if (idx == -1) list.first() else list[(idx + 1) % list.size]
    }

    fun previousLanguage(currentCode: String, enabledCodes: List<String>): KeyboardLanguage {
        val list = getEnabledLanguages(enabledCodes)
        val idx = list.indexOfFirst { it.code == currentCode }
        return if (idx == -1) list.first() else list[(idx - 1 + list.size) % list.size]
    }
}
