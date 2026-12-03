package com.example.tempapp.main.leave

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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tempapp.R
import com.example.tempapp.ui.theme.Error50
import com.example.tempapp.ui.theme.Error600
import com.example.tempapp.ui.theme.Gray100
import com.example.tempapp.ui.theme.Gray200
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

enum class LeaveFilter(val label: String) {
    Review("Review"),
    Approved("Approved"),
    Rejected("Rejected")
}

@Composable
fun LeaveSummaryScreen(
    leaveRequests: List<LeaveRequest>,
    selectedFilter: LeaveFilter,
    onFilterSelected: (LeaveFilter) -> Unit,
    onSubmitLeave: () -> Unit
) {
    val visibleRequests = leaveRequests.filter { it.status.filter == selectedFilter }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Purple25)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 94.dp)
        ) {
            LeaveHero()
            LeaveTotalCard(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-64).dp)
            )
            LeaveFilters(
                selectedFilter = selectedFilter,
                onFilterSelected = onFilterSelected,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-46).dp)
            )
            LeaveSubmittedSection(
                requests = visibleRequests,
                filter = selectedFilter,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-30).dp)
            )
        }
        SubmitLeaveButton(
            modifier = Modifier.align(Alignment.BottomCenter),
            onClick = onSubmitLeave
        )
    }
}

@Composable
private fun LeaveHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(244.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.horizontalGradient(listOf(Purple600, Purple500)))
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 28.dp, end = 142.dp)
        ) {
            Text(
                text = "Leave Summary",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = "Submit Leave",
                color = Color.White.copy(alpha = .94f),
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }
        Image(
            painter = painterResource(R.drawable.rainbow),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 12.dp)
                .padding(top = 37.dp)
                .size(width = 130.dp, height = 90.dp)
        )
        Image(
            painter = painterResource(R.drawable.vali),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 22.dp)
                .size(width = 92.dp, height = 113.dp)
        )
    }
}

@Composable
private fun LeaveTotalCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(16.dp), clip = false)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text("Total Leave", color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Period 1 Jan 2024 - 30 Dec 2024", color = Gray500, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LeaveMetric("Available", "20", Success500, Modifier.weight(1f))
            LeaveMetric("Leave Used", "2", Purple600, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LeaveMetric(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(BorderStroke(1.dp, Gray200), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(6.dp))
            Text(label, color = Gray600, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Text(value, color = Gray900, fontSize = 25.sp, fontWeight = FontWeight.Normal)
    }
}

@Composable
private fun LeaveFilters(
    selectedFilter: LeaveFilter,
    onFilterSelected: (LeaveFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Gray200)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LeaveFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                Text(
                    text = filter.label,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) Purple600 else Color.Transparent)
                        .clickable { onFilterSelected(filter) }
                        .padding(vertical = 7.dp),
                    color = if (selected) Color.White else Gray600,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun LeaveSubmittedSection(
    requests: List<LeaveRequest>,
    filter: LeaveFilter,
    modifier: Modifier = Modifier
) {
    if (requests.isEmpty()) {
        LeaveEmptyState(filter = filter, modifier = modifier)
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            requests.forEach { request -> LeaveTicketCard(request) }
        }
    }
}

@Composable
private fun LeaveEmptyState(filter: LeaveFilter, modifier: Modifier = Modifier) {
    val emptyCopy = when (filter) {
        LeaveFilter.Review -> "You have no leave requests waiting for review."
        LeaveFilter.Approved -> "You have no approved leave requests."
        LeaveFilter.Rejected -> "You have no rejected leave requests."
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Text("Leave Submitted", color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Leave information", color = Gray500, fontSize = 12.sp)
        Spacer(Modifier.height(17.dp))
        Image(
            painter = painterResource(R.drawable.vali_purple),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 64.dp, height = 103.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "No Leave Submitted!",
            modifier = Modifier.fillMaxWidth(),
            color = Gray900,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            emptyCopy,
            modifier = Modifier.fillMaxWidth(),
            color = Gray600,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LeaveTicketCard(request: LeaveRequest) {
    val statusColor = when (request.status) {
        LeaveStatus.Review -> Purple500
        LeaveStatus.Approved -> Success600
        LeaveStatus.Rejected -> Error600
    }
    val statusBackground = when (request.status) {
        LeaveStatus.Review -> Purple100
        LeaveStatus.Approved -> Success50
        LeaveStatus.Rejected -> Error50
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(
                    if (request.status == LeaveStatus.Review) R.drawable.star else R.drawable.calendar
                ),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                colorFilter = ColorFilter.tint(Purple500)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                request.submittedDateLabel,
                modifier = Modifier.weight(1f),
                color = Gray900,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            LeaveStatusChip(request.status, statusBackground, statusColor)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(Color.White)
                .border(BorderStroke(1.dp, Gray200), RoundedCornerShape(9.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            TicketDetail("Leave Date", request.leavePeriodLabel, Modifier.weight(1f))
            TicketDetail(
                "Total Leave",
                request.durationLabel,
                Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            )
        }
        if (request.status != LeaveStatus.Review) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Gray200)
            Spacer(Modifier.height(11.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DecisionIcon(status = request.status, color = statusColor, background = statusBackground)
                Spacer(Modifier.width(6.dp))
                Text(
                    request.decisionDateLabel.orEmpty(),
                    modifier = Modifier.weight(1f),
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text("By", color = Gray600, fontSize = 12.sp)
                Spacer(Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Purple100),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.person),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        colorFilter = ColorFilter.tint(Purple500)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(request.decidedBy.orEmpty(), color = Gray900, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun TicketDetail(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        Text(label, color = Gray500, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Gray900, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun LeaveStatusChip(status: LeaveStatus, background: Color, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DecisionIcon(status = status, color = color, background = background, iconSize = 12.dp)
        Spacer(Modifier.width(4.dp))
        Text(status.filter.label, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DecisionIcon(
    status: LeaveStatus,
    color: Color,
    background: Color,
    iconSize: androidx.compose.ui.unit.Dp = 15.dp
) {
    when (status) {
        LeaveStatus.Review -> Image(
            painter = painterResource(R.drawable.star),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            colorFilter = ColorFilter.tint(color)
        )

        LeaveStatus.Approved -> Image(
            painter = painterResource(R.drawable.done),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            colorFilter = ColorFilter.tint(color)
        )

        LeaveStatus.Rejected -> Canvas(
            modifier = Modifier
                .size(iconSize)
                .clip(CircleShape)
                .background(background)
        ) {
            drawCircle(color = color)
            drawLine(
                color = Color.White,
                start = Offset(this.size.width * .34f, this.size.height * .34f),
                end = Offset(this.size.width * .66f, this.size.height * .66f),
                strokeWidth = this.size.minDimension * .12f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(this.size.width * .66f, this.size.height * .34f),
                end = Offset(this.size.width * .34f, this.size.height * .66f),
                strokeWidth = this.size.minDimension * .12f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SubmitLeaveButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(27.dp))
                .background(Purple600),
            contentAlignment = Alignment.Center
        ) {
            Text("Submit Leave", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
