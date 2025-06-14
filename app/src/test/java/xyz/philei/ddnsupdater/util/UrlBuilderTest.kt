package xyz.philei.ddnsupdater.util

import org.junit.Assert.assertEquals
import org.junit.Test
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers

class UrlBuilderTest {
    @Test
    fun `buildUpdateUrls for DuckDNS returns correct URL`() {
        val hostSettings =
            HostSettings(
                id = 1,
                name = Providers.DUCKDNS.toString(),
                domain = "test.duckdns.org",
                secret = "testsecret",
                status = 0,
                useIpv4 = true,
                useIpv6 = true,
            )
        val ipv4 = "192.168.0.1"
        val ipv6 = "2001:db8::1"
        val expectedUrls = listOf("https://duckdns.org/update?domains=test.duckdns.org&token=testsecret&verbose=true&ip=$ipv4&ipv6=$ipv6")
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for DuckDns returns correct URL ipv4 only`() {
        val hostSettings =
            HostSettings(
                id = 1,
                name = Providers.DUCKDNS.toString(),
                domain = "test.duckdns.org",
                secret = "testsecret",
                status = 0,
                useIpv4 = true,
                useIpv6 = false,
            )
        val ipv4 = "192.168.0.1"
        val ipv6 = null
        val expectedUrls = listOf("https://duckdns.org/update?domains=test.duckdns.org&token=testsecret&verbose=true&ip=$ipv4&ipv6=")
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for DuckDns returns correct URL ipv6 only`() {
        val hostSettings =
            HostSettings(
                id = 1,
                name = Providers.DUCKDNS.toString(),
                domain = "test.duckdns.org",
                secret = "testsecret",
                status = 0,
                useIpv4 = false,
                useIpv6 = true,
            )
        val ipv4 = null
        val ipv6 = "2001:db8::1"
        val expectedUrls = listOf("https://duckdns.org/update?domains=test.duckdns.org&token=testsecret&verbose=true&ip=&ipv6=$ipv6")
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for nsupdate returns correct URL`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NSUPDATE.toString(),
                domain = "test.nsupdate.info",
                secret = "testsecret",
                status = 0,
                useIpv4 = true,
                useIpv6 = true,
            )
        val ipv4 = "192.168.0.1"
        val ipv6 = "2001:db8::1"
        val expectedUrls =
            listOf(
                "https://test.nsupdate.info:${hostSettings.secret}@ipv4.nsupdate.info/nic/update?myip=$ipv4",
                "https://test.nsupdate.info:${hostSettings.secret}@ipv6.nsupdate.info/nic/update?myip=$ipv6",
            )
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for nsupdate returns correct URL ipv4 only`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NSUPDATE.toString(),
                domain = "test.nsupdate.info",
                secret = "testsecret",
                status = 0,
                useIpv4 = true,
                useIpv6 = false,
            )
        val ipv4 = "192.168.0.1"
        val ipv6 = null
        val expectedUrls = listOf("https://test.nsupdate.info:${hostSettings.secret}@ipv4.nsupdate.info/nic/update?myip=$ipv4")
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for nsupdate returns correct URL ipv6 only`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NSUPDATE.toString(),
                domain = "test.nsupdate.info",
                secret = "testsecret",
                status = 0,
                useIpv4 = false,
                useIpv6 = true,
            )
        val ipv4 = null
        val ipv6 = "2001:db8::1"
        val expectedUrls = listOf("https://test.nsupdate.info:${hostSettings.secret}@ipv6.nsupdate.info/nic/update?myip=$ipv6")
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for no-ip returns correct URL`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NOIP.toString(),
                domain = "test.ddns.net",
                secret = "testsecret",
                username = "testuser",
                status = 0,
                useIpv4 = true,
                useIpv6 = true,
            )
        val ipv4 = "192.168.0.1"
        val ipv6 = "2001:db8::1"
        val expectedUrls =
            listOf(
                "https://${hostSettings.username}:${hostSettings.secret}@dynupdate.no-ip.com/nic/update?hostname=${hostSettings.domain}&myip=$ipv4",
                "https://${hostSettings.username}:${hostSettings.secret}@dynupdate.no-ip.com/nic/update?hostname=${hostSettings.domain}&myip=$ipv6",
            )
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for no-ip returns correct URL ipv4 only`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NOIP.toString(),
                domain = "test.ddns.net",
                secret = "testsecret",
                username = "testuser",
                status = 0,
                useIpv4 = true,
                useIpv6 = false,
            )
        val ipv4 = "192.168.0.1"
        val ipv6 = null
        val expectedUrls =
            listOf(
                "https://${hostSettings.username}:${hostSettings.secret}@dynupdate.no-ip.com/nic/update?hostname=${hostSettings.domain}&myip=$ipv4",
            )
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }

    @Test
    fun `buildUpdateUrls for no-ip returns correct URL ipv6 only`() {
        val hostSettings =
            HostSettings(
                id = 2,
                name = Providers.NOIP.toString(),
                domain = "test.ddns.net",
                secret = "testsecret",
                username = "testuser",
                status = 0,
                useIpv4 = false,
                useIpv6 = true,
            )
        val ipv4 = null
        val ipv6 = "2001:db8::1"
        val expectedUrls =
            listOf(
                "https://${hostSettings.username}:${hostSettings.secret}@dynupdate.no-ip.com/nic/update?hostname=${hostSettings.domain}&myip=$ipv6",
            )
        val actualUrls = buildUpdateUrls(hostSettings, ipv4, ipv6)
        assertEquals(expectedUrls, actualUrls)
    }
}
