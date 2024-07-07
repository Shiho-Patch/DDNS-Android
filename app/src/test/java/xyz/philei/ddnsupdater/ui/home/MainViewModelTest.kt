package xyz.philei.ddnsupdater.ui.home

import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.data.repository.HostRepository

@HiltAndroidTest
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private lateinit var viewModel: MainViewModel

    @InjectMocks
    private lateinit var hostRepository: HostRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        hostRepository = mock()
        @Mock
        viewModel = MainViewModel(hostRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onHostNameChanged updates hostNameState`() {
        val newName = "New Host Name"
        viewModel.onHostNameChanged(newName)
        assertEquals(newName, viewModel.hostNameState)
    }

    @Test
    fun `onHostDomainChanged updates hostDomainState`() {
        val newDomain = "newdomain.com"
        viewModel.onHostDomainChanged(newDomain)
        assertEquals(newDomain, viewModel.hostDomainState)
    }

    @Test
    fun `onHostSecretChanged updates hostSecretState`() {
        val newSecret = "newsecret123"
        viewModel.onHostSecretChanged(newSecret)
        assertEquals(newSecret, viewModel.hostSecretState)
    }

    /*@Test
    fun `addHost calls repository addHost`() =
        runTest {
            val newHost =
                HostSettings(
                    id = 0L,
                    name = "${Providers.CUSTOM}",
                    domain = "test.com",
                    secret = "testsecret",
                    status = 0L,
                )
            viewModel.addHost(newHost)
            verify(hostRepository).addHost(newHost)
        }

    @Test
    fun `updateHost calls repository updateHost`() =
        runTest {
            val existingHost =
                HostSettings(
                    id = 1L,
                    name = "${Providers.DUCKDNS}",
                    domain = "test.duckdns.org",
                    secret = "testsecret",
                    status = 1L,
                )
            viewModel.updateHost(existingHost)
            verify(hostRepository).updateHost(existingHost)
        }

    @Test
    fun `deleteHost calls repository deleteHost`() =
        runTest {
            val hostToDelete =
                HostSettings(
                    id = 1L,
                    name = "${Providers.DUCKDNS}",
                    domain = "test.duckdns.org",
                    secret = "testsecret",
                    status = 1L,
                )
            viewModel.deleteHost(hostToDelete)
            verify(hostRepository).deleteHost(hostToDelete)
        }*/

    @Test
    fun `getHostById calls repository getHostById`() =
        runTest {
            val hostId = 1L
            val mockHost =
                HostSettings(
                    id = hostId,
                    name = "${Providers.DUCKDNS}",
                    domain = "test.duckdns.org",
                    secret = "testsecret",
                    status = 1,
                )
            whenever(hostRepository.getHostById(hostId)).thenReturn(
                flowOf(
                    mockHost,
                ),
            )

            val result = viewModel.getHostById(hostId).first()
            assertEquals(mockHost, result)
        }
    // Add more tests for other functions as needed
}
