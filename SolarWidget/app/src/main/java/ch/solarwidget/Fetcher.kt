package ch.solarwidget

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Fetcher {
    /** Ruft den Widget-Link ab und speichert das Ergebnis. Muss ausserhalb des Hauptthreads laufen. */
    fun run(context: Context) {
        val link = Store.link(context)
        if (link.isBlank()) {
            Store.setError(context, "Kein Link gespeichert")
            return
        }

        try {
            val conn = URL(link).openConnection() as HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            conn.useCaches = false
            conn.setRequestProperty("Accept", "application/json")
            conn.setRequestProperty("User-Agent", "SolarWidget/1.0")

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            conn.disconnect()

            val json = JSONObject(body)

            if (code !in 200..299 || json.has("error")) {
                Store.setError(context, json.optString("error", "Fehler $code"))
                return
            }

            val percent = if (json.isNull("percent")) null else json.optDouble("percent")
            val range = if (json.isNull("rangeKm")) null else json.optInt("rangeKm")

            Store.save(
                context,
                WidgetData(
                    hasData = true,
                    percent = percent,
                    rangeKm = range,
                    powerKw = json.optDouble("powerKw", 0.0),
                    charging = json.optBoolean("charging", false),
                    status = json.optString("status", ""),
                    time = json.optString("time", ""),
                    error = ""
                )
            )
        } catch (e: Exception) {
            Store.setError(context, "Keine Verbindung")
        }
    }
}
