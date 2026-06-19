package com.axiora.app.core.connectors

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleConnector @Inject constructor(
    @ApplicationContext private val context: Context
) : CalendarConnector {
    override val id: String = "google_services"
    override val name: String = "Google Workspace"

    override suspend fun isConnected(): Boolean = true // Mock: Needs OAuth
    override suspend fun connect(): Boolean = true
    override suspend fun disconnect(): Boolean = true

    suspend fun scheduleMeeting(title: String, participants: List<String>, startTime: Long): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, title)
                .putExtra(Intent.EXTRA_EMAIL, participants.joinToString(","))
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startTime)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, startTime + 60 * 60 * 1000) // 1 hour later
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
