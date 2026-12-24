package com.example.tabletenniscalendar.data

import android.content.Context
import android.util.Base64
import androidx.core.content.edit

data class EventLink(
    val title: String,
    val url: String
)

object EventLinksPreferences {
    private const val PREFS_NAME = "event_links"
    private const val KEY_PREFIX = "links_"
    private const val SEPARATOR = "|"

    fun load(context: Context): Map<String, List<EventLink>> {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .all
            .mapNotNull { (key, value) ->
                if (!key.startsWith(KEY_PREFIX) || value !is String) return@mapNotNull null
                val links = value.lineSequence().mapNotNull { encoded ->
                    val parts = encoded.split(SEPARATOR, limit = 2)
                    if (parts.size != 2) {
                        null
                    } else {
                        EventLink(
                            title = decode(parts[0]),
                            url = decode(parts[1])
                        )
                    }
                }.toList()
                key.removePrefix(KEY_PREFIX) to links
            }
            .toMap()
    }

    fun save(context: Context, linksByEvent: Map<String, List<EventLink>>) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            clear()
            linksByEvent.forEach { (eventId, links) ->
                if (links.isNotEmpty()) {
                    putString(
                        "$KEY_PREFIX$eventId",
                        links.joinToString("\n") { link ->
                            "${encode(link.title)}$SEPARATOR${encode(link.url)}"
                        }
                    )
                }
            }
        }
    }

    private fun encode(value: String): String =
        Base64.encodeToString(value.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

    private fun decode(value: String): String =
        String(Base64.decode(value, Base64.DEFAULT), Charsets.UTF_8)
}
