package com.feragusper.maleta.network

import com.feragusper.maleta.outcome.domain.DomainError
import com.feragusper.maleta.outcome.domain.Outcome
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Translates the expected failures of [call] into a [DomainError]. Only specific exceptions are
 * caught, so `CancellationException` always reaches the caller.
 */
suspend fun <T> apiCall(call: suspend () -> T): Outcome<T> =
    try {
        Outcome.Success(call())
    } catch (_: IOException) {
        Outcome.Failure(DomainError.Network)
    } catch (_: HttpException) {
        Outcome.Failure(DomainError.Server)
    } catch (_: SerializationException) {
        Outcome.Failure(DomainError.Unknown)
    }
