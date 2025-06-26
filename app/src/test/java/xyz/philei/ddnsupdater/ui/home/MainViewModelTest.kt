package xyz.philei.ddnsupdater.ui.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.InjectMocks
import org.mockito.kotlin.mock
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.util.NetworkConnectivityObserver
import xyz.philei.ddnsupdater.util.UpdateService

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private lateinit var viewModel: MainViewModel

    @InjectMocks
    private lateinit var hostRepository: HostRepository
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private lateinit var updateService: UpdateService
    private lateinit var networkConnectivityObserver: NetworkConnectivityObserver
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        hostRepository = mock()
        userPreferencesRepository = mock()
        updateService = mock()
        networkConnectivityObserver = mock()
        viewModel = MainViewModel(hostRepository, userPreferencesRepository, updateService, networkConnectivityObserver)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onHostNameChanged updates hostNameState`() {
        val newName = "New Host Name"
        viewModel.onHostNameChanged(newName)
        assertEquals(newName, viewModel.inputState.value.name)
    }

    @Test
    fun `onHostDomainChanged updates hostDomainState`() {
        val newDomain = "newdomain.com"
        viewModel.onHostDomainChanged(newDomain)
        assertEquals(newDomain, viewModel.inputState.value.domain)
    }

    @Test
    fun `onHostSecretChanged updates hostSecretState`() {
        val newSecret = "newsecret123"
        viewModel.onHostSecretChanged(newSecret)
        assertEquals(newSecret, viewModel.inputState.value.secret)
    }

    @Test
    fun `onHostUsernameChanged updates hostUsernameState`() {
        val newUsername = "newusername"
        viewModel.onHostUsernameChanged(newUsername)
        assertEquals(newUsername, viewModel.inputState.value.username)
    }

    @Test
    fun `onHostUrlChanged updates hostUrlState`() {
        val newUrl = "newurl.com"
        viewModel.onHostUrlChanged(newUrl)
        assertEquals(newUrl, viewModel.inputState.value.url)
    }
}
