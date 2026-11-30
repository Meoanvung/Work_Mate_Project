package com.example.tempapp.main.task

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tempapp.R
import com.example.tempapp.ui.theme.Error500
import com.example.tempapp.ui.theme.Gray100
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray50
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray600
import com.example.tempapp.ui.theme.Gray700
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple300
import com.example.tempapp.ui.theme.Purple400
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Purple600
import com.example.tempapp.ui.theme.Success50
import com.example.tempapp.ui.theme.Success500
import com.example.tempapp.ui.theme.Success600

private enum class TaskFilter(val label: String, val count: Int) {
    All("All", 3),
    InProgress("In Progress", 2),
    Finish("Finish", 2)
}

private enum class TaskStage {
    ToDo,
    InProgress,
    Done
}

private data class TaskItem(
    val title: String,
    val stage: TaskStage,
    val priority: String,
    val deadline: String,
    val comments: Int,
    val participantLabels: List<String>
)

private val taskItems = listOf(
    TaskItem(
        title = "Wiring Dashboard Analytics",
        stage = TaskStage.InProgress,
        priority = "High",
        deadline = "27 Sept",
        comments = 2,
        participantLabels = listOf("JD", "AM", "LS")
    ),
    TaskItem(
        title = "API Dashboard Analytics Integration",
        stage = TaskStage.InProgress,
        priority = "High",
        deadline = "27 Sept",
        comments = 2,
        participantLabels = listOf("JD", "AM", "LS")
    ),
    TaskItem(
        title = "Slicing Dashboard Analytics",
        stage = TaskStage.Done,
        priority = "High",
        deadline = "27 Sept",
        comments = 2,
        participantLabels = listOf("JD", "AM", "LS")
    ),
    TaskItem(
        title = "Mobile App Design System",
        stage = TaskStage.ToDo,
        priority = "Medium",
        deadline = "28 Sept",
        comments = 5,
        participantLabels = listOf("AR", "MH")
    )
)

@Composable
fun TaskOverviewScreen(onCreateTask: () -> Unit) {
    var selectedFilter by rememberSaveable { mutableStateOf(TaskFilter.InProgress) }
    var showBurnoutStatsScreen by rememberSaveable { mutableStateOf(false) }

    if (showBurnoutStatsScreen) {
        BurnoutStatsScreen(
            onBackClick = { showBurnoutStatsScreen = false }
        )
    } else {
        val visibleTasks = taskItems.filter { task ->
            when (selectedFilter) {
                TaskFilter.All -> true
                TaskFilter.InProgress -> task.stage == TaskStage.InProgress
                TaskFilter.Finish -> task.stage == TaskStage.Done
            }
        }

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
                TaskHero()
                TaskSummaryCard(
                    toDoCount = 5,
                    inProgressCount = 2,
                    doneCount = 1,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .offset(y = (-82).dp)
                )
                BurnoutStatsCard(
                    isFinishState = selectedFilter == TaskFilter.Finish,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .offset(y = (-66).dp)
                        .clickable { showBurnoutStatsScreen = true }
                )
                TaskFilters(
                    selectedFilter = selectedFilter,
                    onFilterSelected = { selectedFilter = it },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .offset(y = (-50).dp)
                )
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .offset(y = (-34).dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    visibleTasks.forEach { task -> TaskCard(task) }
                }
            }
            CreateTaskButton(
                modifier = Modifier.align(Alignment.BottomCenter),
                onClick = onCreateTask
            )
        }
    }
}

@Composable
private fun TaskHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(235.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(Brush.horizontalGradient(listOf(Purple600, Purple500)))
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 28.dp, end = 130.dp)
        ) {
            Text(
                text = "Challanges Awaiting",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Let’s tackle your to do list",
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }
        Image(
            painter = painterResource(R.drawable.task_doc),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 18.dp)
                .size(width = 104.dp, height = 98.dp)
        )
    }
}

@Composable
private fun TaskSummaryCard(
    toDoCount: Int,
    inProgressCount: Int,
    doneCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(16.dp), clip = false)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text(
            text = "Summary of Your Work",
            color = Gray900,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your current task progress",
            color = Gray500,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryBox(
                iconRes = R.drawable.todo,
                label = "To Do",
                count = toDoCount.toString(),
                modifier = Modifier.weight(1f)
            )
            SummaryBox(
                iconRes = R.drawable.in_progress,
                label = "In Progress",
                count = inProgressCount.toString(),
                modifier = Modifier.weight(1f)
            )
            SummaryBox(
                iconRes = R.drawable.done,
                label = "Done",
                count = doneCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryBox(
    iconRes: Int,
    label: String,
    count: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Gray50,
        border = androidx.compose.foundation.BorderStroke(1.dp, Gray200)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = label,
                    color = Gray600,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = count,
                color = Gray900,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BurnoutStatsCard(
    isFinishState: Boolean,
    modifier: Modifier = Modifier
) {
    val badgeText = if (isFinishState) "Poor" else "Good"
    val badgeBg = if (isFinishState) Color(0xFFFFECEB) else Success50
    val badgeTextColor = if (isFinishState) Color(0xFFE53935) else Success600
    val descriptionText = if (isFinishState) {
        "You've completed 8 more tasks than usual, maintain your task with your supervisor"
    } else {
        "You've completed 4 more tasks than usual, maintain your task with your supervisor"
    }
    val faceIcon = if (isFinishState) R.drawable.sad_face else R.drawable.face_summary
    val progressColor = if (isFinishState) Color(0xFFFF7043) else Success500
    val progressFraction = if (isFinishState) 0.80f else 0.35f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp), clip = false)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sprint 20 - Burnout Stats",
                    color = Gray900,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = descriptionText,
            color = Gray500,
            fontSize = 12.sp,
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
                Image(
                    painter = painterResource(faceIcon),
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
                            .fillMaxWidth(progressFraction)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(progressColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskFilters(
    selectedFilter: TaskFilter,
    onFilterSelected: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Gray200)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TaskFilter.entries.forEach { filter ->
                val isSelected = filter == selectedFilter
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) Purple600 else Color.Transparent)
                        .clickable { onFilterSelected(filter) }
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = filter.label,
                        color = if (isSelected) Color.White else Gray600,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    if (!isSelected || filter != TaskFilter.Finish) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Error500 else Gray100),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.count.toString(),
                                color = if (isSelected) Color.White else Gray600,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 11.sp,
                                style = androidx.compose.ui.text.TextStyle(
                                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                        includeFontPadding = false
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(task: TaskItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Task Title Row with Thunder Icon
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Purple600),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.thunder),
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = task.title,
                    color = Gray900,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            // Badges Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Status Badge (Done vs In Progress)
                if (task.stage == TaskStage.Done) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Success50)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.done),
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                colorFilter = ColorFilter.tint(Success600)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Done",
                                fontSize = 11.sp,
                                color = Success600,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Gray100)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "⚙ In Progress",
                            fontSize = 11.sp,
                            color = Gray700,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // High Priority Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Error500)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.flag),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = task.priority,
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Gray200)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (task.stage == TaskStage.Done) 1.0f else 0.65f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Purple600)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Footer: Avatars & Date/Comments
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Overlapping Avatars
                Row {
                    listOf(Purple300, Purple400, Purple500).forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .offset(x = (-idx * 6).dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👤", fontSize = 10.sp)
                        }
                    }
                }

                // Date Pill (calendar.xml) & Comments Pill (message.xml)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Date pill with calendar.xml icon
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(1.dp, Gray200, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.calendar),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                colorFilter = ColorFilter.tint(Gray500)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = task.deadline,
                                color = Gray700,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Comments pill with message.xml icon
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(1.dp, Gray200, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.message),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                colorFilter = ColorFilter.tint(Gray500)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = task.comments.toString(),
                                color = Gray700,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTaskButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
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
            Text("Create Task", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
