package me.kartikarora.icanhazstream.explore

enum class IntegrityVerdict {
    MEETS_STRONG_INTEGRITY,
    MEETS_DEVICE_INTEGRITY,
    UNVERIFIED,
}

fun interface IntegrityVerifier {
    suspend fun verify(callerPackage: String, token: String): IntegrityVerdict
}

class FakeIntegrityVerifier(
    private val verdictsByToken: Map<String, IntegrityVerdict>,
) : IntegrityVerifier {
    override suspend fun verify(callerPackage: String, token: String): IntegrityVerdict =
        verdictsByToken[token] ?: IntegrityVerdict.UNVERIFIED
}

/**
 * Runtime Play Integrity gate for @AppFunction / MCP tool calls.
 * Rejects unverified or tampered callers before any domain action runs.
 */
class PlayIntegrityToolGate(
    private val verifier: IntegrityVerifier,
) {
    suspend fun <T> executeGuarded(
        callerPackage: String,
        integrityToken: String,
        action: suspend () -> T,
    ): T {
        val verdict = verifier.verify(callerPackage, integrityToken)
        if (verdict == IntegrityVerdict.UNVERIFIED) {
            throw SecurityException("Play Integrity check failed for caller: $callerPackage")
        }
        return action()
    }
}
