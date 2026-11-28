// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.core.network

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.api.Operation
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.common.mapFailure
import com.example.agentfoss.core.common.runSuspendCatching

/**
 * Runs the operation and gives back its data. A failure is always an [AppError], so no Apollo type leaves the `data`
 * Layer. A cancellation is rethrown, never captured.
 */
suspend fun <D : Operation.Data> ApolloCall<D>.executeForData(): Result<D> = runSuspendCatching {
    val response = execute()
    val errors = response.errors.orEmpty()
    response.data?.let { data ->
        // Data that comes with errors is partial. What arrived is still worth showing, and the errors are logged.
        if (errors.isNotEmpty()) networkLog.w { "Partial data: ${errors.map { it.message }}" }
        return@runSuspendCatching data
    }
    response.exception?.let { throw it }
    throw if (errors.isNotEmpty()) AppError.GraphQl(errors.map { it.message }) else AppError.Unknown()
}.mapFailure { it.toAppError() }
