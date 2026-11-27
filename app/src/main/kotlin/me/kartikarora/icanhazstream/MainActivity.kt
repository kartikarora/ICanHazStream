package me.kartikarora.icanhazstream

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import me.kartikarora.icanhazstream.explore.FakeIntegrityVerifier
import me.kartikarora.icanhazstream.explore.IntegrityVerdict
import me.kartikarora.icanhazstream.explore.PlayIntegrityToolGate
import me.kartikarora.icanhazstream.navigation.StreamNavGraph
import me.kartikarora.icanhazstream.ui.theme.ICanHazStreamTheme

private data class AgentGateDialogState(
    val blocked: Boolean,
    val title: String,
    val details: String,
)

class MainActivity : ComponentActivity() {

    private val toolGate = PlayIntegrityToolGate(
        FakeIntegrityVerifier(
            mapOf("verified-gemini-token" to IntegrityVerdict.MEETS_STRONG_INTEGRITY),
        ),
    )

    private val gateDialogState = mutableStateOf<AgentGateDialogState?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleAgentIntent(intent)
        setContent {
            ICanHazStreamTheme {
                StreamNavGraph()
                val dialogState = gateDialogState.value
                if (dialogState != null) {
                    AlertDialog(
                        onDismissRequest = { gateDialogState.value = null },
                        title = {
                            Text(
                                text = dialogState.title,
                                color = if (dialogState.blocked) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                        },
                        text = { Text(dialogState.details) },
                        confirmButton = {
                            TextButton(onClick = { gateDialogState.value = null }) {
                                Text("Dismiss")
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAgentIntent(intent)
    }

    private fun handleAgentIntent(intent: Intent?) {
        val action = intent?.getStringExtra("agent_action") ?: return
        val callerPackage = intent.getStringExtra("caller_package") ?: "unknown.caller"
        val integrityToken = intent.getStringExtra("integrity_token") ?: ""

        lifecycleScope.launch {
            try {
                toolGate.executeGuarded(callerPackage, integrityToken) {
                    gateDialogState.value = AgentGateDialogState(
                        blocked = false,
                        title = "VERIFIED CALLER — CONFIRM ACTION",
                        details = "Caller: $callerPackage\nAction: $action\n\nPlay Integrity passed. Biometric confirmation required before mutating watchlist.",
                    )
                }
            } catch (e: SecurityException) {
                gateDialogState.value = AgentGateDialogState(
                    blocked = true,
                    title = "BLOCKED BY PLAY INTEGRITY",
                    details = "Caller: $callerPackage\nAction: $action\n\n${e.message}",
                )
            }
        }
    }
}
