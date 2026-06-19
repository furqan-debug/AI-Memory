package com.axiora.app.core.connectors

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WhatsAppConnector @Inject constructor() : MessagingConnector {
    override val id: String = "whatsapp"
    override val name: String = "WhatsApp"

    override suspend fun isConnected(): Boolean = true // Mock check if app installed
    override suspend fun connect(): Boolean = true
    override suspend fun disconnect(): Boolean = false

    suspend fun sendMessage(phoneNumber: String, message: String): Boolean {
        // Implementation for WhatsApp Accessibility Service / Intent
        return true
    }
}
