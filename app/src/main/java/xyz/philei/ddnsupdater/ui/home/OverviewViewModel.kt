package xyz.philei.ddnsupdater.ui.home

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.ProviderSettings
import xyz.philei.ddnsupdater.utils.RetrofitClient
import xyz.philei.ddnsupdater.utils.buildUrl


class OverviewViewModel : ViewModel() {
    private val _mainState = mutableStateOf(MainState())
    val mainState: State<MainState> = _mainState
    fun updateIp(provider: ProviderSettings) {
        viewModelScope.launch {
            _mainState.value = _mainState.value.copy(
                loading = true
            )
            try {
                val reply = RetrofitClient.create(provider).updateIp(buildUrl(provider))
                provider.status.response = reply
                Log.d("updateIp", reply)
                Log.d("updateIp", provider.status.response)

                _mainState.value = _mainState.value.copy(
                    loading = false,
                    error = null,
                    response = reply
                )
            } catch (e: Exception) {
                _mainState.value = _mainState.value.copy(
                    loading = false,
                    error = "${e.message}"
                )
            }
        }
    }

    fun getCurrentIp(provider: ProviderSettings) {
        viewModelScope.launch {
            try {
                val reply = RetrofitClient.create(provider).getIp(buildUrl(provider))

            } catch (e: Exception) {
                _mainState.value = _mainState.value.copy(
                    loading = false,
                    error = "${e.message}"
                )
            }
        }
    }

}

data class MainState(
    val loading: Boolean = false,
    val error: String? = null,
    val response: String? = null
)