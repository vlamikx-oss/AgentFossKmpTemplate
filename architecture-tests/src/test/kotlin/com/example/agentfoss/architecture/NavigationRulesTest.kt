package com.example.agentfoss.architecture

import kotlin.test.Test

/** Navigation keys work on every platform. */
class NavigationRulesTest {
    @Test
    fun `every NavKey is registered in a SerializersModule`() {
        val mainText = ProjectSources.main.joinToString("\n") { it.text.withoutComments() }
        val violations = ProjectSources.main.flatMap { file ->
            (file.classes() + file.objects())
                .filter { key -> key.parents().any { it.name.substringBefore('<') == "NavKey" } }
                .filterNot { key ->
                    Regex("""subclass\(\s*${Regex.escape(key.name)}::class""").containsMatchIn(mainText)
                }
                .map { key ->
                    AgentRule.NAV_01.message(
                        what = "NavKey ${key.name} isn't registered, so desktop can't save a back stack holding it",
                        where = key.where,
                        fix = "add subclass(${key.name}::class, ${key.name}.serializer()) to the " +
                            "polymorphic(NavKey::class) block of ${file.moduleName}'s SerializersModule",
                    )
                }
        }
        assertNoViolations(violations)
    }
}
