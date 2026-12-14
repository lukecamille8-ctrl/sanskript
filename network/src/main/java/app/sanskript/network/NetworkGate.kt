package app.sanskript.network

import java.util.concurrent.ConcurrentHashMap

sealed class NetworkResult {
    data class Success(val responseBody: String, val bytesIn: Long) : NetworkResult()
    data class Error(val cause: String) : NetworkResult()
    data class Denied(val reason: String) : NetworkResult()
}

class NetworkGate(
    val ledger: PrivacyLedger = PrivacyLedger()
) {
    @Volatile
    var currentMode: NetworkMode = NetworkMode.OFFLINE

    private val allowedFeatures = ConcurrentHashMap.newKeySet<String>()

    fun setFeatureAllowed(feature: String, allowed: Boolean) {
        if (allowed) {
            allowedFeatures.add(feature)
        } else {
            allowedFeatures.remove(feature)
        }
    }

    fun isFeatureAllowed(feature: String): Boolean {
        return allowedFeatures.contains(feature)
    }

    fun executeRequest(
        feature: String,
        host: String,
        requestBytes: Long,
        call: () -> NetworkResult
    ): NetworkResult {
        if (currentMode == NetworkMode.OFFLINE || currentMode == NetworkMode.RESTRICTED_SENSITIVE_FIELD) {
            ledger.logEntry(feature, host, 0, 0, "denied")
            return NetworkResult.Denied("Egress blocked: mode is $currentMode")
        }

        if (!isFeatureAllowed(feature)) {
            ledger.logEntry(feature, host, 0, 0, "denied")
            return NetworkResult.Denied("Feature '$feature' is not allowed for network access")
        }

        return try {
            when (val result = call()) {
                is NetworkResult.Success -> {
                    ledger.logEntry(feature, host, requestBytes, result.bytesIn, "ok")
                    result
                }
                is NetworkResult.Error -> {
                    ledger.logEntry(feature, host, requestBytes, 0, "error")
                    result
                }
                is NetworkResult.Denied -> {
                    ledger.logEntry(feature, host, 0, 0, "denied")
                    result
                }
            }
        } catch (e: Exception) {
            ledger.logEntry(feature, host, requestBytes, 0, "error")
            NetworkResult.Error("Network call failed: ${e.message}")
        }
    }
}
