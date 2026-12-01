package ch.solarwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(56), dp(20), dp(24))
        }

        val title = TextView(this).apply {
            text = "Solar Widget"
            textSize = 24f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        val info = TextView(this).apply {
            text = "1. Widget-Link aus der Solar-App einfügen und speichern.\n" +
                "2. Widget hinzufügen (Button unten oder Startbildschirm lange drücken → Widgets → Solar Widget).\n" +
                "3. Tippe auf das Widget, um die Werte sofort zu aktualisieren."
            setPadding(0, dp(12), 0, dp(16))
        }

        val linkInput = EditText(this).apply {
            hint = "https://…/widget?t=…"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                InputType.TYPE_TEXT_VARIATION_URI
            minLines = 3
            gravity = Gravity.TOP
            setText(Store.link(this@MainActivity))
        }

        val saveButton = Button(this).apply {
            text = "Link speichern und aktualisieren"
            setOnClickListener {
                val value = linkInput.text.toString().trim()
                if (!value.startsWith("https://")) {
                    Toast.makeText(this@MainActivity, "Der Link muss mit https:// beginnen.", Toast.LENGTH_LONG).show()
                } else {
                    Store.setLink(this@MainActivity, value)
                    Scheduler.ensure(this@MainActivity)
                    Scheduler.now(this@MainActivity)
                    Toast.makeText(this@MainActivity, "Gespeichert. Werte werden geladen …", Toast.LENGTH_SHORT).show()
                    statusView.postDelayed({ showStatus() }, 4000)
                }
            }
        }

        val pinButton = Button(this).apply {
            text = "Widget zum Startbildschirm hinzufügen"
            setOnClickListener {
                val manager = AppWidgetManager.getInstance(this@MainActivity)
                if (manager.isRequestPinAppWidgetSupported) {
                    manager.requestPinAppWidget(
                        ComponentName(this@MainActivity, SolarWidgetReceiver::class.java),
                        null,
                        null
                    )
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Bitte den Startbildschirm lange drücken → Widgets → Solar Widget.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        val refreshButton = Button(this).apply {
            text = "Jetzt aktualisieren"
            setOnClickListener {
                Scheduler.now(this@MainActivity)
                statusView.postDelayed({ showStatus() }, 4000)
            }
        }

        statusView = TextView(this).apply {
            setPadding(0, dp(20), 0, 0)
        }

        column.addView(title)
        column.addView(info)
        column.addView(linkInput)
        column.addView(saveButton)
        column.addView(pinButton)
        column.addView(refreshButton)
        column.addView(statusView)

        setContentView(ScrollView(this).apply { addView(column) })

        Scheduler.ensure(this)
    }

    override fun onResume() {
        super.onResume()
        showStatus()
    }

    private fun showStatus() {
        val d = Store.read(this)
        statusView.text = when {
            Store.link(this).isBlank() -> "Noch kein Link gespeichert."
            !d.hasData && d.error.isNotBlank() -> "Fehler: ${d.error}"
            !d.hasData -> "Noch keine Daten abgerufen."
            else -> {
                val pct = d.percent?.let { "${Math.round(it)} %" } ?: "Startwert fehlt"
                val range = d.rangeKm?.let { "$it km" } ?: "–"
                val power = String.format(Locale.US, "%.1f", d.powerKw)
                "Letzter Stand ${d.time}: $pct · $range · ${d.status} ($power kW)" +
                    if (d.error.isNotBlank()) "\nHinweis: ${d.error}" else ""
            }
        }
    }
}
