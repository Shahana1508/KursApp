package az.example.kurs.ui.rate_history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import az.example.kurs.domain.model.RatePoint
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale

@Composable
fun RateHistoryScreen(
    from: String,
    to: String,
    state: RateHistoryState,
    onBackClick: () -> Unit,
    onAction: (RateHistoryAction) -> Unit
) {
    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFF5F6FA)).verticalScroll(rememberScrollState())
        .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Rate History",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        //  Currency Pair
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${from} / ${to}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Historical exchange rate",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        // Current rate
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Current exchange rate",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = state.currentRate,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = state.percentageChange,
                    color = if (state.percentageChange.startsWith("-")) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Minimum and maximum rates
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RateStatistic(
                modifier = Modifier.weight(1f),
                title = "Minimum",
                value = state.minRate
            )

            RateStatistic(
                modifier = Modifier.weight(1f),
                title = "Maximum",
                value = state.maxRate
            )
        }

        Card(modifier = Modifier.fillMaxWidth()){
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Last 30 days",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)

                when{
                    state.isLoading ->{
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    state.error!=null ->{
                        Column(modifier=Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally){
                            Text(
                                text = state.error,
                                color = MaterialTheme.colorScheme.error
                            )

                            Button(
                                onClick = {
                                    onAction(RateHistoryAction.RetryClicked)
                                }
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                    state.rates.isEmpty() ->{
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No historical data available")
                        }
                    }
                    else ->{
                        RateHistoryChart(state.rates)
                    }
                }
            }
        }

    }
}

@Composable
fun RateStatistic(
    modifier: Modifier = Modifier,
    title: String,
    value: String
) {
    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}



@Composable
fun RateHistoryChart(
    points: List<RatePoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val sortedPoints = points.sortedBy { it.date }
    val rates = sortedPoints.map { it.rate.toFloat() }

    val minRate = rates.minOrNull() ?: return
    val maxRate = rates.maxOrNull() ?: return

    // Add a little space above and below the chart.
    val rawRange = maxRate - minRate
    val padding = if (rawRange == 0f) {
        (kotlin.math.abs(minRate) * 0.05f).coerceAtLeast(0.01f)
    } else {
        rawRange * 0.08f
    }

    val chartMin = minRate - padding
    val chartMax = maxRate + padding
    val range = chartMax - chartMin

    val dateFormatter = DateTimeFormatter.ofPattern(
        "MMM d",
        LocalLocale.current.platformLocale
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        val leftSpace = 65.dp.toPx()
        val rightSpace = 12.dp.toPx()
        val topSpace = 16.dp.toPx()
        val bottomSpace = 38.dp.toPx()

        val chartWidth = size.width - leftSpace - rightSpace
        val chartHeight = size.height - topSpace - bottomSpace

        val left = leftSpace
        val right = leftSpace + chartWidth
        val top = topSpace
        val bottom = topSpace + chartHeight

        // Convert each exchange rate into an X/Y coordinate.
        val pointsOnChart = rates.mapIndexed { index, rate ->

            val x = if (rates.size == 1) {
                left + chartWidth / 2
            } else {
                left + index.toFloat() / (rates.size - 1) * chartWidth
            }

            val y = bottom - ((rate - chartMin) / range * chartHeight)

            Offset(x, y)
        }

        // Prepare native Android text drawing.
        val textPaint = android.graphics.Paint(
            android.graphics.Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = android.graphics.Color.DKGRAY
            textSize = 11.dp.toPx()
            textAlign = android.graphics.Paint.Align.RIGHT
        }

        // Draw Y-axis labels and horizontal grid lines.
        val ySteps = 4

        for (i in 0..ySteps) {
            val fraction = i.toFloat() / ySteps
            val y = bottom - fraction * chartHeight
            val value = chartMin + fraction * range

            drawLine(
                color = Color.LightGray,
                start = Offset(left, y),
                end = Offset(right, y),
                strokeWidth = 1.dp.toPx()
            )

            drawContext.canvas.nativeCanvas.drawText(
                String.format(Locale.getDefault(), "%.4f", value),
                left - 8.dp.toPx(),
                y + 4.dp.toPx(),
                textPaint
            )
        }

        // Draw X and Y axes.
        drawLine(
            color = Color.DarkGray,
            start = Offset(left, top),
            end = Offset(left, bottom),
            strokeWidth = 1.dp.toPx()
        )

        drawLine(
            color = Color.DarkGray,
            start = Offset(left, bottom),
            end = Offset(right, bottom),
            strokeWidth = 1.dp.toPx()
        )

        // Draw X-axis date labels: first, middle, and last.
        val dateIndices = listOf(
            0,
            sortedPoints.size / 2,
            sortedPoints.lastIndex
        ).distinct()

        textPaint.textAlign = android.graphics.Paint.Align.CENTER

        dateIndices.forEach { index ->
            val x = pointsOnChart[index].x

            val dateLabel = sortedPoints[index].date.format(dateFormatter)

            drawContext.canvas.nativeCanvas.drawText(
                dateLabel,
                x,
                bottom + 24.dp.toPx(),
                textPaint
            )
        }

        // Draw the exchange-rate line.
        val path = Path().apply {
            moveTo(pointsOnChart.first().x, pointsOnChart.first().y)

            pointsOnChart.drop(1).forEach { point ->
                lineTo(point.x, point.y)
            }
        }

        drawPath(
            path = path,
            color = Color(0xFF2878D0),
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Draw a circle for every data point.
        pointsOnChart.forEach { point ->
            drawCircle(
                color = Color(0xFF2878D0),
                radius = 3.dp.toPx(),
                center = point
            )
        }
    }
}

@Preview
@Composable
fun showRateStatistic(){
    RateStatistic(modifier = Modifier, title = "Minimum", value = "1000")
}