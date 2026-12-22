package com.feragusper.maleta.outcome.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class OutcomeTest {

    private val success: Outcome<Int> = Outcome.Success(2)
    private val failure: Outcome<Int> = Outcome.Failure(DomainError.Network)

    @Test
    fun `map transforms the value of a success`() {
        assertEquals(Outcome.Success("2"), success.map { it.toString() })
    }

    @Test
    fun `map keeps the error of a failure`() {
        assertEquals(Outcome.Failure(DomainError.Network), failure.map { it.toString() })
    }

    @Test
    fun `flatMap returns the outcome of the next operation`() {
        assertEquals(Outcome.Success(3), success.flatMap { Outcome.Success(it + 1) })
        assertEquals(
            Outcome.Failure(DomainError.Server),
            success.flatMap { Outcome.Failure(DomainError.Server) },
        )
    }

    @Test
    fun `flatMap does not run the next operation after a failure`() {
        var executed = false

        val outcome = failure.flatMap {
            executed = true
            Outcome.Success(it)
        }

        assertEquals(Outcome.Failure(DomainError.Network), outcome)
        assertEquals(false, executed)
    }
}
