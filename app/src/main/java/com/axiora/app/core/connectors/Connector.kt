package com.axiora.app.core.connectors

interface Connector {
    val id: String
    val name: String
    suspend fun isConnected(): Boolean
    suspend fun connect(): Boolean
    suspend fun disconnect(): Boolean
}

interface PlatformConnector : Connector
interface MessagingConnector : Connector
interface CalendarConnector : Connector
