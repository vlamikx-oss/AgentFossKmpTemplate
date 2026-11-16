package com.example.agentfoss.feature.characters.data

import com.example.agentfoss.core.common.BuildInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/**
 * The remote data source the app uses: the live API, or the bundled characters when the app is built as the offline
 * sample (ADR-0009). The GraphQL source comes through a provider, so the offline sample never creates it.
 */
@ContributesBinding(AppScope::class)
@Inject
internal class SelectedCharacterRemoteDataSource(
    buildInfo: BuildInfo,
    graphQl: () -> GraphQlCharacterRemoteDataSource,
) : CharacterRemoteDataSource by if (buildInfo.offlineSample) FakeCharacterRemoteDataSource() else graphQl()
