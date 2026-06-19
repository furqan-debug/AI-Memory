package com.axiora.app.core.hardware

interface InputDevice {
    val deviceId: String
    val name: String
    val type: DeviceType

    suspend fun startListening()
    suspend fun stopListening()
    suspend fun sendFeedback(message: String)
}

enum class DeviceType {
    PHONE,
    WATCH,
    EARBUDS,
    WEARABLE
}

class PhoneInput(override val deviceId: String) : InputDevice {
    override val name: String = "Smartphone"
    override val type: DeviceType = DeviceType.PHONE

    override suspend fun startListening() {}
    override suspend fun stopListening() {}
    override suspend fun sendFeedback(message: String) {}
}

class WatchInput(override val deviceId: String) : InputDevice {
    override val name: String = "Smartwatch"
    override val type: DeviceType = DeviceType.WATCH

    override suspend fun startListening() {}
    override suspend fun stopListening() {}
    override suspend fun sendFeedback(message: String) {}
}

class EarbudInput(override val deviceId: String) : InputDevice {
    override val name: String = "Earbuds"
    override val type: DeviceType = DeviceType.EARBUDS

    override suspend fun startListening() {}
    override suspend fun stopListening() {}
    override suspend fun sendFeedback(message: String) {}
}

class WearableInput(override val deviceId: String) : InputDevice {
    override val name: String = "AI Wearable Pin"
    override val type: DeviceType = DeviceType.WEARABLE

    override suspend fun startListening() {}
    override suspend fun stopListening() {}
    override suspend fun sendFeedback(message: String) {}
}
