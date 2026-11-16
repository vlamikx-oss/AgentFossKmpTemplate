package com.example.agentfoss.feature.characters.presentation

import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.domain.CharacterRepository

/** A repository that gives the [answers] in turn, one per call, and then keeps giving the last one. */
internal class FakeCharacterRepository(
    private val answers: List<Result<List<Character>>>,
) : CharacterRepository {

    constructor(answer: Result<List<Character>>) : this(listOf(answer))

    private var calls = 0

    override suspend fun characters(): Result<List<Character>> = answers[minOf(calls++, answers.lastIndex)]
}
