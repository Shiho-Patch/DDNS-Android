package xyz.philei.ddnsupdater.data.repository

import xyz.philei.ddnsupdater.data.model.ProviderSettings

class ProviderSettingsDao {
    // in-memory plaintext for testing
    val duckDns = ProviderSettings(1,"duckdns", "xyzphileiddnsupdater",
        "fa15bdfb-eaed-4faf-8971-47c264392868")

    val nsupdate = ProviderSettings(2,"nsupdate","xyzphileiddnsupdater.nsupdate.info",
        "rVMK3ZfNUe")

    fun getProviders(): List<ProviderSettings> {
        return listOf(duckDns, nsupdate)
    }
}