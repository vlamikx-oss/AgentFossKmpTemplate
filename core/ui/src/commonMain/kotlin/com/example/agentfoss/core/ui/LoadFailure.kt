package com.example.agentfoss.core.ui

import com.example.agentfoss.core.common.AppError

/** Why something couldn't be loaded, in the terms the user is told. [LoadFailureMessage] shows it. */
enum class LoadFailure {
    /** No connection, or no answer in time. Trying again once the connection is back can help. */
    Network,

    /** The server answered with an error. Trying again a little later can help. */
    Server,

    /** Anything else. */
    Unknown,
    ;

    companion object {
        /** What to tell the user about [error], which a repository gave as its failure. */
        fun of(error: Throwable): LoadFailure = when (error) {
            // Exhaustive, so a new kind of `AppError` has to be placed here.
            is AppError -> when (error) {
                is AppError.Network -> Network
                is AppError.Http, is AppError.GraphQl -> Server
                // Trying again won't make a missing item appear, but the user is told no more than "went wrong".
                is AppError.NotFound, is AppError.Unknown -> Unknown
            }
            // A repository's failure is always an `AppError`, so this is a bug. Trying again is still harmless.
            else -> Unknown
        }
    }
}
