package com.example.tempapp.main.expense

import android.graphics.Paint

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tempapp.R
import com.example.tempapp.ui.theme.Error50
import com.example.tempapp.ui.theme.Error600
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray400
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray600
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Purple600
import com.example.tempapp.ui.theme.Success50
import com.example.tempapp.ui.theme.Success500
import com.example.tempapp.ui.theme.Success600

@Composable
fun ExpenseSummaryScreen(
    expenseRequests: List<ExpenseRequest>,
    selectedFilter: ExpenseFilter,
    onFilterSelected: (ExpenseFilter) -> Unit,
    onSubmitExpense: () -> Unit
) {
    val visibleRequests = expenseRequests.filter { it.status.filter == selectedFilter }
    val counts = ExpenseFilter.entries.associateWith { filter ->
        expenseRequests.count { it.status.filter == filter }
    }

    Box(modifier = Modifier.fillMaxSize().background(Purple25)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            ExpenseHero()
            ExpenseTotalCard(
                modifier = Modifier.padding(horizontal = 14.dp).offset(y = (-83).dp)
            )
            ExpenseFilters(
                selectedFilter = selectedFilter,
                counts = counts,
                onFilterSelected = onFilterSelected,
                modifier = Modifier.padding(horizontal = 14.dp).offset(y = (-52).dp)
            )
            ExpenseList(
                requests = visibleRequests,
                filter = selectedFilter,
                modifier = Modifier.padding(horizontal = 14.dp).offset(y = (-36).dp)
            )
        }
        SubmitExpenseButton(
            modifier = Modifier.align(Alignment.BottomCenter),
            onClick = onSubmitExpense
        )
    }
}

@Composable
private fun ExpenseHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.horizontalGradient(listOf(Purple600, Purple500)))
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 30.dp, top = 28.dp, end = 150.dp)
        ) {
            Text("Expense Summary", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Claim your expenses here.", color = Color.White.copy(alpha = .94f), fontSize = 15.sp)
        }
        Image(
            painter = painterResource(R.drawable.rainbow),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 24.dp, y = 14.dp).size(width = 136.dp, height = 92.dp)
        )
        Image(
            painter = painterResource(R.drawable.credit_card),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 26.dp).size(width = 104.dp, height = 104.dp)
        )
    }
}

@Composable
private fun ExpenseTotalCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(11.dp, RoundedCornerShape(12.dp), clip = false)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text("Total Expense", color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Period 1 Jan 2024 - 30 Dec 2024", color = Gray500, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpenseMetric("Total", "\$1010", R.drawable.expense, Purple500, Modifier.weight(1f))
            ExpenseMetric("Review", "\$455", R.drawable.tax, Color(0xFFF79009), Modifier.weight(1f))
            ExpenseMetric("Approved", "\$555", R.drawable.done, Success500, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ExpenseMetric(label: String, value: String, icon: Int, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(BorderStroke(1.dp, Gray200), RoundedCornerShape(8.dp))
            .padding(horizontal = 11.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(icon), null, Modifier.size(15.dp), colorFilter = ColorFilter.tint(accent))
            Spacer(Modifier.width(5.dp))
            Text(label, color = Gray600, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(7.dp))
        Text(value, color = Gray900, fontSize = 24.sp, fontWeight = FontWeight.Normal)
    }
}

@Composable
private fun ExpenseFilters(
    selectedFilter: ExpenseFilter,
    counts: Map<ExpenseFilter, Int>,
    onFilterSelected: (ExpenseFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = Color.White, border = BorderStroke(1.dp, Gray200)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(46.dp).padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpenseFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                val count = counts[filter].orZero()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) Purple600 else Color.Transparent)
                        .clickable { onFilterSelected(filter) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) Color.White else Gray600,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (count > 0) {
                            FilterCountBadge(count = count, selected = selected)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterCountBadge(count: Int, selected: Boolean) {
    val background = if (selected) Color(0xFFF04438) else Gray200
    val foreground = if (selected) Color.White else Gray500

    Canvas(modifier = Modifier.size(17.dp)) {
        drawCircle(color = background)
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = foreground.toArgb()
                textSize = 9.sp.toPx()
                typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.DEFAULT,
                    android.graphics.Typeface.BOLD
                )
                textAlign = Paint.Align.CENTER
            }
            val baseline = (this.size.height - (paint.descent() + paint.ascent())) / 2f
            canvas.nativeCanvas.drawText(count.toString(), this.size.width / 2f, baseline, paint)
        }
    }
}

@Composable
private fun ExpenseList(requests: List<ExpenseRequest>, filter: ExpenseFilter, modifier: Modifier = Modifier) {
    if (requests.isEmpty()) {
        ExpenseEmptyState(filter, modifier)
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            requests.forEach { ExpenseTicketCard(it) }
        }
    }
}

@Composable
private fun ExpenseTicketCard(request: ExpenseRequest) {
    val statusColor = when (request.status) {
        ExpenseStatus.Review -> Purple500
        ExpenseStatus.Approved -> Success600
        ExpenseStatus.Rejected -> Error600
    }
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color.White).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.expense), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(Purple500))
            Spacer(Modifier.width(7.dp))
            Text(request.submittedDateLabel, color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFFFCFCFD)).border(BorderStroke(1.dp, Gray200), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            ExpenseDetail("Type", request.typeLabel, Modifier.weight(1f))
            ExpenseDetail("Total Expense", request.totalExpenseLabel, Modifier.weight(1f), Alignment.End)
        }
        if (request.status != ExpenseStatus.Review) {
            Spacer(Modifier.height(15.dp))
            ExpenseDecisionFooter(
                status = request.status,
                label = request.decisionLabel.orEmpty(),
                decidedBy = request.decidedBy.orEmpty(),
                color = statusColor
            )
        }
    }
}

@Composable
private fun ExpenseDecisionFooter(
    status: ExpenseStatus,
    label: String,
    decidedBy: String,
    color: Color
) {
    Box(modifier = Modifier.fillMaxWidth().height(27.dp)) {
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpenseDecisionMark(status = status, color = color)
            Spacer(Modifier.width(6.dp))
            Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("By", color = Gray900, fontSize = 14.sp)
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier.size(27.dp).clip(CircleShape).background(Purple100),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(R.drawable.person), null, Modifier.size(16.dp), colorFilter = ColorFilter.tint(Purple500))
            }
            Spacer(Modifier.width(5.dp))
            Text(decidedBy, color = Gray900, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ExpenseDecisionMark(status: ExpenseStatus, color: Color) {
    Canvas(modifier = Modifier.size(17.dp)) {
        drawCircle(color = color)
        val stroke = this.size.minDimension * .13f
        if (status == ExpenseStatus.Approved) {
            drawLine(
                color = Color.White,
                start = Offset(this.size.width * .27f, this.size.height * .53f),
                end = Offset(this.size.width * .44f, this.size.height * .68f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(this.size.width * .44f, this.size.height * .68f),
                end = Offset(this.size.width * .73f, this.size.height * .34f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        } else {
            drawLine(
                color = Color.White,
                start = Offset(this.size.width * .33f, this.size.height * .33f),
                end = Offset(this.size.width * .67f, this.size.height * .67f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(this.size.width * .67f, this.size.height * .33f),
                end = Offset(this.size.width * .33f, this.size.height * .67f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ExpenseDetail(label: String, value: String, modifier: Modifier = Modifier, alignment: Alignment.Horizontal = Alignment.Start) {
    Column(modifier, horizontalAlignment = alignment) {
        Text(label, color = Gray500, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = Gray900, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ExpenseEmptyState(filter: ExpenseFilter, modifier: Modifier = Modifier) {
    val description = when (filter) {
        ExpenseFilter.Review -> "You have no expense claims waiting for review."
        ExpenseFilter.Approved -> "You have no approved expense claims."
        ExpenseFilter.Rejected -> "You have no rejected expense claims."
    }
    Column(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.expense), null, Modifier.size(44.dp), colorFilter = ColorFilter.tint(Purple500))
        Spacer(Modifier.height(12.dp))
        Text("No Expense Submitted!", color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(description, color = Gray600, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SubmitExpenseButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(27.dp)).background(Brush.horizontalGradient(listOf(Purple500, Purple600))),
            contentAlignment = Alignment.Center
        ) { Text("Submit Expense", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    }
}

private fun Int?.orZero(): Int = this ?: 0
