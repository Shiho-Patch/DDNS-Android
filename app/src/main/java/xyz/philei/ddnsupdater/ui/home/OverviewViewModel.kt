package xyz.philei.ddnsupdater.ui.home

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.utils.updateService


class OverviewViewModel : ViewModel() {
    private val _mainState = mutableStateOf(MainState())
    val mainState: State<MainState> = _mainState
    fun updateIp(url:String) {
        viewModelScope.launch {
            _mainState.value = _mainState.value.copy(
                loading = true
            )
            try {
                val actualUrl = "https://www.duckdns.org/$url"
                Log.d("Retrofit", "URL: $actualUrl");

                val reply = updateService.updateIp(url)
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

    fun back() {
        _mainState.value = _mainState.value.copy(
            loading = false,
            error = null
        )
    }

}

data class MainState(
    val loading: Boolean = false,
    val error: String? = null,
    val response: String? = null
)