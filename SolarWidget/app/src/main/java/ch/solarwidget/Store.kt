package ch.solarwidget

import android.content.Context

data class WidgetData(
    val hasData: Boolean,
    val percent: Double?,
    val rangeKm: Int?,
    val powerKw: Double,
    val charging: Boolean,
    val status: String,
    val time: String,
    val error: String
)

object Store {
    private const val PREFS = "solar_widget"

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun link(c: Context): String = prefs(c).getString("link", "") ?: ""

    fun setLink(c: Context, value: String) {
        prefs(c).edit().putString("link", value.trim()).apply()
    }

    fun save(c: Context, d: WidgetData) {
        prefs(c).edit()
            .putBoolean("hasData", true)
            .putString("percent", d.percent?.toString() ?: "")
            .putInt("range", d.rangeKm ?: -1)
            .putFloat("power", d.powerKw.toFloat())
            .putBoolean("charging", d.charging)
            .putString("status", d.status)
            .putString("time", d.time)
            .putString("error", d.error)
            .apply()
    }

    fun setError(c: Context, message: String) {
        prefs(c).edit().putString("error", message).apply()
    }

    fun read(c: Context): WidgetData {
        val p = prefs(c)
        val range = p.getInt("range", -1)
        return WidgetData(
            hasData = p.getBoolean("hasData", false),
            percent = p.getString("percent", "")?.toDoubleOrNull(),
            rangeKm = if (range >= 0) range else null,
            powerKw = p.getFloat("power", 0f).toDouble(),
            charging = p.getBoolean("charging", false),
            status = p.getString("status", "") ?: "",
            time = p.getString("time", "") ?: "",
            error = p.getString("error", "") ?: ""
        )
    }
}
