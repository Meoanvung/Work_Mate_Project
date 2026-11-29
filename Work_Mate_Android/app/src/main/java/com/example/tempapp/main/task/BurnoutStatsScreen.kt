package com.example.tempapp.main.task

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tempapp.R
import com.example.tempapp.ui.theme.Gray100
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray400
import com.example.tempapp.ui.theme.Gray50
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple50
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple600
import com.example.tempapp.ui.theme.Success50
import com.example.tempapp.ui.theme.Success500
import com.example.tempapp.ui.theme.Success600

@Composable
fun BurnoutStatsScreen(
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Purple25)
    ) {
        // Top Bar Header as a distinct White Card Surface
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Purple50)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "‹",
                        fontSize = 24.sp,
                        color = Purple600,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.offset(y = (-2).dp)
                    )
                }

                Text(
                    text = "Burnout Stats",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 36.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        // Scrollable Content Cards
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Burnout Stats Header Card
            BurnoutStatsSummaryCard()

            // Card 2: Working Level Bar Chart
            WorkingLevelChartCard()

            // Card 3: Working Period Line Chart
            WorkingPeriodChartCard()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BurnoutStatsSummaryCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Burnout Stats",
                        color = Gray900,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Success50)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Good",
                            color = Success600,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "You've maintain your task at the right pace! keep it up!",
                color = Gray500,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Gray50,
                border = androidx.compose.foundation.BorderStroke(1.dp, Gray200)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.face_summary),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Gray200)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.35f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Success500)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkingLevelChartCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Working Level",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Gray900
            )
            Text(
                text = "Your story point so far",
                fontSize = 13.sp,
                color = Gray500,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Gray100)
            )

            Spacer(Modifier.height(16.dp))

            // Chart Container
            val gridHeight = 120.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                // 1. Horizontal Grid Lines & Y-Axis Labels
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 32.dp)
                            .height(gridHeight)
                    ) {
                        val stepY = size.height / 4f
                        for (i in 0..4) {
                            val y = i * stepY
                            drawLine(
                                color = Gray100,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }

                    listOf(
                        "120" to 0.0f,
                        "110" to 0.25f,
                        "100" to 0.50f,
                        "90" to 0.75f,
                        "80" to 1.0f
                    ).forEach { (label, fraction) ->
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            color = Gray400,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(y = (gridHeight.value * fraction - 6).dp)
                        )
                    }
                }

                // 2. Bar Columns sitting EXACTLY on line 80 baseline
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Top
                ) {
                    val bars = listOf(
                        SprintLevelData("Sprint 1", 95, isHighlighted = false),
                        SprintLevelData("Sprint 2", 101, isHighlighted = false),
                        SprintLevelData("Sprint 3", 95, isHighlighted = false),
                        SprintLevelData("Sprint 4", 113, isHighlighted = true),
                        SprintLevelData("Sprint 5", 108, isHighlighted = false)
                    )

                    bars.forEach { item ->
                        val barHeight = ((item.value - 80f) / 40f * gridHeight.value).dp

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(gridHeight)
                                    .width(24.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    if (item.isHighlighted) {
                                        Text(
                                            text = item.value.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Gray900,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(16.dp)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (item.isHighlighted) Purple600 else Gray100)
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.label,
                                fontSize = 10.sp,
                                fontWeight = if (item.isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                color = if (item.isHighlighted) Gray900 else Gray400
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SprintLevelData(
    val label: String,
    val value: Int,
    val isHighlighted: Boolean
)

@Composable
private fun WorkingPeriodChartCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Working Period",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Gray900
            )
            Text(
                text = "Average your working period",
                fontSize = 13.sp,
                color = Gray500,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Gray100)
            )

            Spacer(Modifier.height(16.dp))

            // Line Chart Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("60 hrs", "50 hrs", "40 hrs", "30 hrs", "20 hrs").forEach { label ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                color = Gray400,
                                modifier = Modifier.width(38.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(Gray100)
                            )
                        }
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 42.dp, top = 6.dp, bottom = 24.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    val p0 = Offset(width * 0.08f, height * 0.62f) // May
                    val p1 = Offset(width * 0.28f, height * 0.62f) // Jun
                    val p2 = Offset(width * 0.48f, height * 0.62f) // Jul
                    val pPeak = Offset(width * 0.68f, height * 0.18f) // Aug (Peak)
                    val p3 = Offset(width * 0.88f, height * 0.62f) // Sept

                    val areaPath = Path().apply {
                        moveTo(p0.x, p0.y)
                        lineTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        lineTo(pPeak.x, pPeak.y)
                        lineTo(p3.x, p3.y)
                        lineTo(p3.x, height)
                        lineTo(p0.x, height)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Purple600.copy(alpha = 0.30f),
                                Purple100.copy(alpha = 0.05f)
                            )
                        )
                    )

                    val linePath = Path().apply {
                        moveTo(p0.x, p0.y)
                        lineTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        lineTo(pPeak.x, pPeak.y)
                        lineTo(p3.x, p3.y)
                    }

                    drawPath(
                        path = linePath,
                        color = Purple600,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    listOf(p0, p1, p2, p3, pPeak).forEach { pt ->
                        drawCircle(color = Color.White, radius = 4.dp.toPx(), center = pt)
                        drawCircle(color = Purple600, radius = 4.dp.toPx(), center = pt, style = Stroke(1.8.dp.toPx()))
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(x = 175.dp, y = 2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Gray900)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "46 hrs",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(start = 44.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val months = listOf(
                        "May" to false,
                        "Jun" to false,
                        "Jul" to false,
                        "Aug" to true,
                        "Sept" to false
                    )
                    months.forEach { (month, isHighlighted) ->
                        Text(
                            text = month,
                            fontSize = 10.sp,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                            color = if (isHighlighted) Gray900 else Gray400
                        )
                    }
                }
            }
        }
    }
}
