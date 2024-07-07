package xyz.philei.ddnsupdater.util

import org.junit.Assert.assertEquals
import org.junit.Test
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers

class UrlBuilderTest {
    @Test
    fun `buildUrl for DuckDNS returns correct URL`() {
        val hostSettings =
            HostSettings(
                id = 1,
                name = Providers.DUCKDNS.toString(),
                domain = "test.duckdns.org",
                secret = "testsecret",
                status = 0,
            )
        val expectedUrl = "https://duckdns.org/update?domains=test.duckdns.org&token=testsecret&verbose=true&ip="
        val actualUrl = buildUrl(hostSettings)
        assertEquals(expectedUrl, actualUrl)
    }

    @Test
    fun `buildUrl for nsupdate returns correct URL`()  {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NSUPDATE.toString(),
                domain = "test.nsupdate.info",
                secret = "testsecret",
                status = 0,
            )
        val expectedUrl = "https://test.nsupdate.info:testsecret@ipv4.nsupdate.info/nic/update"
        val actualUrl = buildUrl(hostSettings)
        assertEquals(expectedUrl, actualUrl)
    }

    @Test
    fun `getBaseUrl for DuckDNS returns correct base URL`() {
        val hostSettings =
            HostSettings(
                id = 1,
                name = Providers.DUCKDNS.toString(),
                domain = "test.duckdns.org",
                secret = "testsecret",
                status = 0,
            )
        val expectedBaseUrl = "https://duckdns.org/"
        val actualBaseUrl = getBaseUrl(hostSettings)
        assertEquals(expectedBaseUrl, actualBaseUrl)
    }

    @Test
    fun `getBaseUrl for nsupdate returns correct base URL`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NSUPDATE.toString(),
                domain = "test.nsupdate.info",
                secret = "testsecret",
                status = 0,
            )
        val expectedBaseUrl = "https://test.nsupdate.info:testsecret@ipv4.nsupdate.info"
        val actualBaseUrl = getBaseUrl(hostSettings)
        assertEquals(expectedBaseUrl, actualBaseUrl)
    }
}
