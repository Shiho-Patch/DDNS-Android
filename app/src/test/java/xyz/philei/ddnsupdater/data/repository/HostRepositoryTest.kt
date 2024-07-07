package xyz.philei.ddnsupdater.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.Providers

class HostRepositoryTest {
    private lateinit var hostRepository: HostRepository
    private lateinit var hostSettingsDao: HostSettingsDao
    private lateinit var hostStatusDao: HostStatusDao
    private lateinit var hostStatusLogDao: HostStatusLogDao

    @Before
    fun setup() {
        hostSettingsDao = mock()
        hostStatusDao = mock()
        hostStatusLogDao = mock()
        hostRepository = HostRepository(hostSettingsDao, hostStatusDao, hostStatusLogDao)
    }

    @Test
    fun `getAllHosts returns all hosts from dao`() =
        runTest {
            val mockHosts =
                listOf(
                    HostSettings(1, "${Providers.DUCKDNS}", "test1.duckdns.org", "secret1", 1),
                    HostSettings(2, "${Providers.NSUPDATE}", "test2.nsupdate.info", "secret2", 2),
                )
            whenever(hostSettingsDao.getAllHosts()).thenReturn(flowOf(mockHosts))

            val result = hostRepository.getAllHosts().first()
            assertEquals(mockHosts, result)
        }

    @Test
    fun `getHostById returns correct host from dao`() =
        runTest {
            val hostId = 1L
            val mockHost = HostSettings(hostId, "${Providers.DUCKDNS}", "test.duckdns.org", "secret", 1)
            whenever(hostSettingsDao.getHostById(hostId)).thenReturn(flowOf(mockHost))

            val result = hostRepository.getHostById(hostId).first()
            assertEquals(mockHost, result)
        }

    @Test
    fun `addHost calls dao insertHost`() =
        runTest {
            val newHost = HostSettings(0, "${Providers.CUSTOM}", "newhost.com", "newsecret", 0)
            hostRepository.addHost(newHost)
            verify(hostSettingsDao).addHost(newHost)
        }

    @Test
    fun `updateHost calls dao updateHost`() =
        runTest {
            val existingHost = HostSettings(1, "${Providers.DUCKDNS}", "test.duckdns.org", "secret", 1)
            hostRepository.updateHost(existingHost)
            verify(hostSettingsDao).updateHost(existingHost)
        }

    @Test
    fun `deleteHost calls dao deleteHost`() =
        runTest {
            val hostToDelete = HostSettings(1, "${Providers.DUCKDNS}", "test.duckdns.org", "secret", 1)
            hostRepository.deleteHost(hostToDelete)
            verify(hostSettingsDao).deleteHost(hostToDelete)
        }

    @Test
    fun `getAllHostStatus returns all hosts from dao`() =
        runTest {
            val mockHosts =
                listOf(
                    HostStatus(1, "test1.duckdns.org", "secret1", "OK"),
                    HostStatus(2, "test2.nsupdate.info", "secret2", "ERROR"),
                )
            whenever(hostStatusDao.getAllHostStatus()).thenReturn(flowOf(mockHosts))

            val result = hostRepository.getAllHostStatus().first()
            assertEquals(mockHosts, result)
        }

    @Test
    fun `getHostStatusById returns correct host from dao`() =
        runTest {
            val hostId = 1L
            val mockHost = HostStatus(hostId, "test.duckdns.org", "secret", "OK")
            whenever(hostStatusDao.getHostStatusById(hostId)).thenReturn(flowOf(mockHost))

            val result = hostRepository.getHostStatusById(hostId).first()
            assertEquals(mockHost, result)
        }

    @Test
    fun `updateHostStatus calls dao updateHostStatus`() =
        runTest {
            val existingHost = HostStatus(1, "test.duckdns.org", "secret", "OK")
            hostRepository.updateHostStatus(existingHost)
            verify(hostStatusDao).updateHostStatus(existingHost)
        }

    @Test
    fun `deleteHostStatus calls dao deleteHostStatus`() =
        runTest {
            val hostToDelete = HostStatus(1, "test.duckdns.org", "secret", "OK")
            hostRepository.deleteHostStatus(hostToDelete)
            verify(hostStatusDao).deleteHostStatus(hostToDelete)
        }
}
