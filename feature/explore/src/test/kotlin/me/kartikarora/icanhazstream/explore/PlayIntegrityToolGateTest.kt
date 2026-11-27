package me.kartikarora.icanhazstream.explore

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class PlayIntegrityToolGateTest {

    private val verifier = FakeIntegrityVerifier(
        verdictsByToken = mapOf(
            "valid-strong-token" to IntegrityVerdict.MEETS_STRONG_INTEGRITY,
            "tampered-token" to IntegrityVerdict.UNVERIFIED,
        ),
    )
    private val gate = PlayIntegrityToolGate(verifier)

    @Test
    fun `verified caller executes guarded tool action`() = runTest {
        val result = gate.executeGuarded(
            callerPackage = "com.google.android.googlequicksearchbox",
            integrityToken = "valid-strong-token",
        ) {
            "Added Dune: Part Two to watchlist"
        }

        assertEquals("Added Dune: Part Two to watchlist", result)
    }

    @Test
    fun `unverified caller is rejected before tool action runs`() {
        var actionExecuted = false

        assertThrows(SecurityException::class.java) {
            kotlinx.coroutines.runBlocking {
                gate.executeGuarded(
                    callerPackage = "com.untrusted.agent",
                    integrityToken = "tampered-token",
                ) {
                    actionExecuted = true
                    "Should never run"
                }
            }
        }

        assertFalse(actionExecuted)
    }
}
