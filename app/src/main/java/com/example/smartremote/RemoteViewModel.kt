package com.example.smartremote

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class RemoteViewModel : ViewModel() {
    var tvName by mutableStateOf("Living Room TV")
    var isPowerOn by mutableStateOf(true)
    var isTouchpadMode by mutableStateOf(false)
    var isConnected by mutableStateOf(false)

    fun togglePower() {
        isPowerOn = !isPowerOn
        sendCommand("power")
    }

    fun setTouchpadMode(enabled: Boolean) {
        isTouchpadMode = enabled
    }

    fun sendCommand(command: String) {
        // Logic to send command via Socket or HTTP to TV
        println("Sending command: $command")
    }

    fun wakeTv(macAddress: String) {
        viewModelScope.launch {
            WakeOnLan.send(macAddress)
        }
    }
}
