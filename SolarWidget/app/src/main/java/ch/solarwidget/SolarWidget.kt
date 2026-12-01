package ch.solarwidget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.util.Locale

class SolarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = Store.read(context)
        provideContent { WidgetContent(data) }
    }
}

class SolarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SolarWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Scheduler.ensure(context)
        Scheduler.now(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Scheduler.cancel(context)
    }
}

/** Tippen auf das Widget lädt die Werte sofort neu. */
class RefreshAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        Scheduler.now(context)
    }
}

@Composable
private fun WidgetContent(d: WidgetData) {
    val pct = d.percent

    val white = ColorProvider(Color.White)
    val muted = ColorProvider(Color(0xFF9DB1A6))
    val accent = ColorProvider(Color(0xFFB9F5D4))
    val errorColor = ColorProvider(Color(0xFFFF8585))

    val level = when {
        pct == null -> Color(0xFF9DB1A6)
        pct < 20 -> Color(0xFFEF5350)
        pct < 50 -> Color(0xFFF0A928)
        else -> Color(0xFF2FD47C)
    }

    val pctText = if (pct == null) "– %" else "${Math.round(pct)} %"
    val rangeText = if (d.rangeKm == null) "– km" else "${d.rangeKm} km"

    val statusLine = when {
        !d.hasData -> "Noch keine Daten"
        pct == null -> "Startwert fehlt"
        d.charging -> "Lädt · ${String.format(Locale.US, "%.1f", d.powerKw)} kW"
        else -> d.status
    }
    val timeLine = if (d.time.isBlank()) "" else "Stand ${d.time}"

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF10231D)))
            .cornerRadius(22.dp)
            .padding(14.dp)
            .clickable(actionRunCallback<RefreshAction>()),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.Bottom
        ) {
            Text(
                text = pctText,
                style = TextStyle(color = white, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = rangeText,
                style = TextStyle(color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        LinearProgressIndicator(
            progress = ((pct ?: 0.0) / 100.0).toFloat().coerceIn(0f, 1f),
            modifier = GlanceModifier.fillMaxWidth().height(10.dp),
            color = ColorProvider(level),
            backgroundColor = ColorProvider(Color(0x33FFFFFF))
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = statusLine,
            style = TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        )

        if (timeLine.isNotEmpty()) {
            Text(
                text = timeLine,
                style = TextStyle(color = muted, fontSize = 11.sp)
            )
        }

        if (d.error.isNotBlank()) {
            Text(
                text = d.error,
                style = TextStyle(color = errorColor, fontSize = 11.sp)
            )
        }
    }
}
