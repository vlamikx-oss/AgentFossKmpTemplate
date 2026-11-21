package com.example.agentfoss.buildlogic

/** A JVM's default locale, as its `user.language` and `user.country` system properties give it. */
internal data class JvmLocale(val language: String, val country: String)

/**
 * The JVM locale of a POSIX locale name such as `de_DE.UTF-8`, or null for the C locale or no name. The encoding and
 * the modifier are dropped.
 */
internal fun jvmLocaleOf(name: String): JvmLocale? {
    val base = name.substringBefore('.').substringBefore('@')
    if (base.isEmpty() || base == "C" || base == "POSIX") return null
    return JvmLocale(language = base.substringBefore('_'), country = base.substringAfter('_', missingDelimiterValue = ""))
}

/**
 * The locale name that sets the language of messages, read through [environment]: `LC_ALL`, then `LC_MESSAGES`, then
 * `LANG`, the first one set and not empty, as POSIX has it.
 */
internal fun messagesLocaleName(environment: (String) -> String?): String? =
    listOf("LC_ALL", "LC_MESSAGES", "LANG").firstNotNullOfOrNull { name -> environment(name)?.takeIf { it.isNotEmpty() } }
