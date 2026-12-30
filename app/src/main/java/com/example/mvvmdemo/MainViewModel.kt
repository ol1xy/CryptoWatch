package com.example.mvvmdemo

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel: ViewModel() {

    private val apiClient = CryptoApiClient()
    val currentPrice = MutableLiveData<String>()
    val history = MutableLiveData<List<String>>(emptyList())
    val errorMessage = MutableLiveData<String?>()

    private var timerJob: Job? = null
    val isTimerRunning = MutableLiveData(false)


    fun startTimer(crypto: String, fiat: String, intervalSeconds: Int) {
        stopTimer()
        isTimerRunning.value = true
        timerJob = viewModelScope.launch { while (isActive) {
            loadPrice(crypto, fiat)
            delay(intervalSeconds * 1000L)
        } }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        isTimerRunning.value = false

    }

    fun loadPrice(crypto: String, fiat: String) {
        viewModelScope.launch {
            try {
                val price = apiClient.fetchPrice(crypto, fiat)
                val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                val priceText = "$crypto → $fiat: %.2f".format(price)
                currentPrice.value = priceText
                history.value = listOf("[$time] $priceText") + (history.value ?: emptyList())
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Ошибка загрузки"
            }
        }
    }

    fun clearError() { errorMessage.value = null }

}