package app.sanskript.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NetworkGateTest {

    private lateinit var ledger: PrivacyLedger
    private lateinit var gate: NetworkGate

    @Before
    fun setUp() {
        ledger = PrivacyLedger()
        gate = NetworkGate(ledger)
    }

    @Test
    fun offlineMode_blocksEgress_andLogsDeniedEntryWithoutPayload() {
        gate.currentMode = NetworkMode.OFFLINE
        gate.setFeatureAllowed("translate", true)

        val result = gate.executeRequest("translate", "api.translate.org", 128) {
            NetworkResult.Success("Translated text payload", 256)
        }

        assertTrue("Result must be Denied in Offline mode", result is NetworkResult.Denied)

        val entries = ledger.getEntries()
        assertEquals(1, entries.size)
        val entry = entries[0]
        assertEquals("translate", entry.feature)
        assertEquals("api.translate.org", entry.host)
        assertEquals(0L, entry.bytesOut)
        assertEquals(0L, entry.bytesIn)
        assertEquals("denied", entry.result)

        // Verify that LedgerEntry contains NO payload properties
        val fields = LedgerEntry::class.java.declaredFields.map { it.name }
        assertFalse("LedgerEntry must never contain a payload field", fields.contains("payload"))
        assertFalse("LedgerEntry must never contain a body field", fields.contains("body"))
        assertFalse("LedgerEntry must never contain a text field", fields.contains("text"))
    }

    @Test
    fun cloudAssistedMode_allowedFeature_executesAndLogsOkEntry() {
        gate.currentMode = NetworkMode.CLOUD_ASSISTED
        gate.setFeatureAllowed("translate", true)

        val result = gate.executeRequest("translate", "api.translate.org", 128) {
            NetworkResult.Success("OK", 512)
        }

        assertTrue("Result must be Success when allowed in Cloud-Assisted mode", result is NetworkResult.Success)

        val entries = ledger.getEntries()
        assertEquals(1, entries.size)
        val entry = entries[0]
        assertEquals("translate", entry.feature)
        assertEquals("api.translate.org", entry.host)
        assertEquals(128L, entry.bytesOut)
        assertEquals(512L, entry.bytesIn)
        assertEquals("ok", entry.result)
    }

    @Test
    fun restrictedSensitiveFieldMode_blocksEgress() {
        gate.currentMode = NetworkMode.RESTRICTED_SENSITIVE_FIELD
        gate.setFeatureAllowed("ai", true)

        val result = gate.executeRequest("ai", "ai.service.org", 256) {
            NetworkResult.Success("Response", 128)
        }

        assertTrue("Result must be Denied in RESTRICTED_SENSITIVE_FIELD mode", result is NetworkResult.Denied)
        val entries = ledger.getEntries()
        assertEquals(1, entries.size)
        assertEquals("denied", entries[0].result)
    }
}
