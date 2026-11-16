package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.core.common.BuildInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Qualifier

/**
 * The remote data source the app uses: the live API, or the bundled characters when the app is built as the offline
 * sample (ADR-0009). The live source comes through a function, so the offline sample never creates it.
 */
@ContributesBinding(AppScope::class)
@Inject
internal class SelectedCharacterRemoteDataSource(
    buildInfo: BuildInfo,
    @LiveSource live: () -> CharacterRemoteDataSource,
) : CharacterRemoteDataSource by if (buildInfo.offlineSample) FakeCharacterRemoteDataSource() else live()

/** Marks the remote data source that calls the live API. Only [SelectedCharacterRemoteDataSource] asks for it. */
@Qualifier
internal annotation class LiveSource
