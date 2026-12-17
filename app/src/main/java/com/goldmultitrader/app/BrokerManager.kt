
package com.goldmultitrader.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class BrokerProfile(
    val id: String = UUID.randomUUID().toString(),
    val brokerName: String,
    val serverName: String = "",
    val accountLabel: String = "",
    val symbolMappings: Map<String, String> = emptyMap(),
    val enabled: Boolean = true
)

class BrokerManager(context: Context) {

    private val prefs = context.getSharedPreferences(
        "multi_broker_settings",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val BROKERS_KEY = "brokers"
        private const val ACTIVE_BROKER_KEY = "active_broker"
    }

    fun getAllBrokers(): List<BrokerProfile> {
        val raw = prefs.getString(BROKERS_KEY, "[]") ?: "[]"

        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<BrokerProfile>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val mappingsJson = item.optJSONObject("symbolMappings")
                    ?: JSONObject()

                val mappings = mutableMapOf<String, String>()

                mappingsJson.keys().forEach { key ->
                    mappings[key] = mappingsJson.optString(key)
                }

                result.add(
                    BrokerProfile(
                        id = item.optString("id"),
                        brokerName = item.optString("brokerName"),
                        serverName = item.optString("serverName"),
                        accountLabel = item.optString("accountLabel"),
                        symbolMappings = mappings,
                        enabled = item.optBoolean("enabled", true)
                    )
                )
            }

            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveAllBrokers(brokers: List<BrokerProfile>) {
        val array = JSONArray()

        brokers.forEach { broker ->
            val mappings = JSONObject()

            broker.symbolMappings.forEach { (key, value) ->
                mappings.put(key, value)
            }

            val item = JSONObject().apply {
                put("id", broker.id)
                put("brokerName", broker.brokerName)
                put("serverName", broker.serverName)
                put("accountLabel", broker.accountLabel)
                put("symbolMappings", mappings)
                put("enabled", broker.enabled)
            }

            array.put(item)
        }

        prefs.edit()
            .putString(BROKERS_KEY, array.toString())
            .apply()
    }

    fun addBroker(broker: BrokerProfile): Boolean {
        if (broker.brokerName.isBlank()) return false

        val brokers = getAllBrokers().toMutableList()

        if (brokers.any { it.id == broker.id }) return false

        brokers.add(broker)
        saveAllBrokers(brokers)

        if (getActiveBrokerId() == null) {
            setActiveBroker(broker.id)
        }

        return true
    }

    fun updateBroker(broker: BrokerProfile): Boolean {
        if (broker.brokerName.isBlank()) return false

        val brokers = getAllBrokers().toMutableList()
        val index = brokers.indexOfFirst { it.id == broker.id }

        if (index == -1) return false

        brokers[index] = broker
        saveAllBrokers(brokers)
        return true
    }

    fun removeBroker(id: String): Boolean {
        val brokers = getAllBrokers().toMutableList()
        val removed = brokers.removeAll { it.id == id }

        if (!removed) return false

        saveAllBrokers(brokers)

        if (getActiveBrokerId() == id) {
            prefs.edit()
                .remove(ACTIVE_BROKER_KEY)
                .apply()

            brokers.firstOrNull { it.enabled }?.let {
                setActiveBroker(it.id)
            }
        }

        return true
    }

    fun setActiveBroker(id: String): Boolean {
        val broker = getAllBrokers()
            .firstOrNull { it.id == id && it.enabled }
            ?: return false

        prefs.edit()
            .putString(ACTIVE_BROKER_KEY, broker.id)
            .apply()

        return true
    }

    fun getActiveBrokerId(): String? {
        return prefs.getString(ACTIVE_BROKER_KEY, null)
    }

    fun getActiveBroker(): BrokerProfile? {
        val id = getActiveBrokerId()

        return getAllBrokers().firstOrNull {
            it.id == id && it.enabled
        }
    }

    fun resolveSymbol(
        brokerId: String,
        standardSymbol: String
    ): String? {
        val broker = getAllBrokers()
            .firstOrNull { it.id == brokerId && it.enabled }
            ?: return null

        return broker.symbolMappings[standardSymbol]
            ?.takeIf { it.isNotBlank() }
            ?: standardSymbol
    }

    fun setSymbolMapping(
        brokerId: String,
        standardSymbol: String,
        brokerSymbol: String
    ): Boolean {
        if (
            standardSymbol.isBlank() ||
            brokerSymbol.isBlank()
        ) return false

        val broker = getAllBrokers()
            .firstOrNull { it.id == brokerId }
            ?: return false

        val updatedMappings = broker.symbolMappings.toMutableMap()
        updatedMappings[standardSymbol] = brokerSymbol

        return updateBroker(
            broker.copy(symbolMappings = updatedMappings)
        )
    }
}
