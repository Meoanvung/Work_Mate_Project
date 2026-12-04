package com.example.tempapp.main.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tempapp.R
import com.example.tempapp.main.attendant.AttendantDetailScreen
import com.example.tempapp.main.attendant.AttendantScreen
import com.example.tempapp.main.attendant.ClockInAreaScreen
import com.example.tempapp.main.attendant.ClockInDetailScreen
import com.example.tempapp.main.attendant.SelfiePreviewScreen
import com.example.tempapp.main.expense.ExpenseDraft
import com.example.tempapp.main.expense.ExpenseFilter
import com.example.tempapp.main.expense.ExpenseRequest
import com.example.tempapp.main.expense.ExpenseStatus
import com.example.tempapp.main.expense.ExpenseSubmissionScreen
import com.example.tempapp.main.expense.ExpenseSummaryScreen
import com.example.tempapp.main.expense.seedExpenseRequests
import com.example.tempapp.main.leave.LeaveDraft
import com.example.tempapp.main.leave.LeaveFilter
import com.example.tempapp.main.leave.LeaveRequest
import com.example.tempapp.main.leave.LeaveStatus
import com.example.tempapp.main.leave.LeaveSubmissionScreen
import com.example.tempapp.main.leave.LeaveSummaryScreen
import com.example.tempapp.main.leave.seedLeaveRequests
import com.example.tempapp.main.navigation.MainBottomNavigation
import com.example.tempapp.main.navigation.MainDestination
import com.example.tempapp.main.profile.ProfileActivity
import com.example.tempapp.main.task.CreateTaskDraft
import com.example.tempapp.main.task.CreateTaskScreen
import com.example.tempapp.main.task.TaskComment
import com.example.tempapp.main.task.TaskDetailScreen
import com.example.tempapp.main.task.TaskFilter
import com.example.tempapp.main.task.TaskItem
import com.example.tempapp.main.task.TaskOverviewScreen
import com.example.tempapp.main.task.TaskStage
import com.example.tempapp.main.task.seedTaskItems
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray400
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray600
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple300
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Purple600

private enum class AttendancePage {
    Overview,
    ClockInArea,
    SelfiePreview,
    ClockInDetail,
    AttendantDetail
}

private enum class TaskPage {
    Overview,
    Create,
    Detail
}

private enum class LeavePage {
    Summary,
    Submit
}

private enum class ExpensePage {
    Summary,
    Submit
}

private data class HomeMeeting(
    val title: String,
    val timeLabel: String,
    val participantInitials: List<String>,
    val extraParticipants: Int = 0
)

private data class HomeTaskSummary(
    val title: String,
    val stageLabel: String,
    val priorityLabel: String,
    val progress: Float,
    val participantInitials: List<String>,
    val dueLabel: String,
    val commentCount: Int
)

private val seededHomeMeetings = listOf(
    HomeMeeting(
        title = "Townhall Meeting",
        timeLabel = "01:30 AM - 02:00 AM",
        participantInitials = listOf("AR", "JT", "LX"),
        extraParticipants = 3
    ),
    HomeMeeting(
        title = "Dashboard Report",
        timeLabel = "01:30 AM - 02:00 AM",
        participantInitials = listOf("TD", "EP", "JS")
    )
)

private val seededHomeTasks = listOf(
    HomeTaskSummary(
        title = "Wiring Dashboard Analytics",
        stageLabel = "In Progress",
        priorityLabel = "High",
        progress = .86f,
        participantInitials = listOf("AR", "JT", "LX"),
        dueLabel = "27 April",
        commentCount = 2
    )
)

@Composable
fun HomeScreen(
    showWelcomeInitially: Boolean,
    onMessagesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    var selectedDestination by rememberSaveable { mutableStateOf(MainDestination.Home) }
    var showWelcome by rememberSaveable { mutableStateOf(showWelcomeInitially) }
    var isClockedIn by rememberSaveable { mutableStateOf(false) }
    var isOnBreak by rememberSaveable { mutableStateOf(false) }
    var clockInNote by rememberSaveable { mutableStateOf("") }
    var showClockInSuccess by rememberSaveable { mutableStateOf(false) }
    var isClockedOutToday by rememberSaveable { mutableStateOf(false) }
    var showClockOutConfirmation by rememberSaveable { mutableStateOf(false) }
    var showClockOutSuccess by rememberSaveable { mutableStateOf(false) }
    var showHistoryExportSuccess by rememberSaveable { mutableStateOf(false) }
    var attendancePage by rememberSaveable { mutableStateOf(AttendancePage.Overview) }
    var taskPage by rememberSaveable { mutableStateOf(TaskPage.Overview) }
    var tasks by remember { mutableStateOf(seedTaskItems) }
    var selectedTask by remember { mutableStateOf<TaskItem?>(null) }
    var selectedTaskFilter by rememberSaveable { mutableStateOf(TaskFilter.InProgress) }
    var leavePage by rememberSaveable { mutableStateOf(LeavePage.Summary) }
    var selectedLeaveFilter by rememberSaveable { mutableStateOf(LeaveFilter.Review) }
    var leaveRequests by remember { mutableStateOf(seedLeaveRequests) }
    var pendingLeaveDraft by remember { mutableStateOf<LeaveDraft?>(null) }
    var showLeaveConfirmation by rememberSaveable { mutableStateOf(false) }
    var showLeaveSuccess by rememberSaveable { mutableStateOf(false) }
    var expensePage by rememberSaveable { mutableStateOf(ExpensePage.Summary) }
    var selectedExpenseFilter by rememberSaveable { mutableStateOf(ExpenseFilter.Review) }
    var expenseRequests by remember { mutableStateOf(seedExpenseRequests) }
    var pendingExpenseDraft by remember { mutableStateOf<ExpenseDraft?>(null) }
    var showExpenseConfirmation by rememberSaveable { mutableStateOf(false) }
    var showExpenseSuccess by rememberSaveable { mutableStateOf(false) }
    var pendingTaskDraft by remember { mutableStateOf<CreateTaskDraft?>(null) }
    var showTaskCreateConfirmation by rememberSaveable { mutableStateOf(false) }
    var showTaskCreateSuccess by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = selectedDestination != MainDestination.Home || showClockInSuccess || showClockOutConfirmation || showClockOutSuccess || showHistoryExportSuccess || showTaskCreateConfirmation || showTaskCreateSuccess || showLeaveConfirmation || showLeaveSuccess || showExpenseConfirmation || showExpenseSuccess) {
        if (showExpenseSuccess) {
            showExpenseSuccess = false
            expensePage = ExpensePage.Summary
            selectedExpenseFilter = ExpenseFilter.Review
        } else if (showExpenseConfirmation) {
            showExpenseConfirmation = false
        } else if (showLeaveSuccess) {
            showLeaveSuccess = false
            leavePage = LeavePage.Summary
        } else if (showLeaveConfirmation) {
            showLeaveConfirmation = false
        } else if (showTaskCreateSuccess) {
            showTaskCreateSuccess = false
            taskPage = TaskPage.Overview
        } else if (showTaskCreateConfirmation) {
            showTaskCreateConfirmation = false
            pendingTaskDraft = null
        } else if (showClockOutSuccess) {
            showClockOutSuccess = false
        } else if (showClockOutConfirmation) {
            showClockOutConfirmation = false
        } else if (showHistoryExportSuccess) {
            showHistoryExportSuccess = false
        } else if (showClockInSuccess) {
            showClockInSuccess = false
        } else if (selectedDestination == MainDestination.Task && taskPage == TaskPage.Detail) {
            selectedTask = null
            taskPage = TaskPage.Overview
        } else if (selectedDestination == MainDestination.Task && taskPage == TaskPage.Create) {
            taskPage = TaskPage.Overview
        } else if (selectedDestination == MainDestination.Leave && leavePage == LeavePage.Submit) {
            leavePage = LeavePage.Summary
        } else if (selectedDestination == MainDestination.Expense && expensePage == ExpensePage.Submit) {
            expensePage = ExpensePage.Summary
        } else if (selectedDestination == MainDestination.Calendar) {
            attendancePage = when (attendancePage) {
                AttendancePage.AttendantDetail -> AttendancePage.Overview
                AttendancePage.ClockInDetail -> AttendancePage.SelfiePreview
                AttendancePage.SelfiePreview -> AttendancePage.ClockInArea
                AttendancePage.ClockInArea -> AttendancePage.Overview
                AttendancePage.Overview -> {
                    selectedDestination = MainDestination.Home
                    AttendancePage.Overview
                }
            }
        } else {
            selectedDestination = MainDestination.Home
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
                .then(if (showWelcome || showClockInSuccess || showClockOutConfirmation || showClockOutSuccess || showHistoryExportSuccess || showTaskCreateConfirmation || showTaskCreateSuccess || showLeaveConfirmation || showLeaveSuccess || showExpenseConfirmation || showExpenseSuccess) Modifier.blur(7.dp) else Modifier)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (selectedDestination) {
                    MainDestination.Calendar -> when (attendancePage) {
                        AttendancePage.Overview -> AttendantScreen(
                            isClockedIn = isClockedIn,
                            isClockedOutToday = isClockedOutToday,
                            isOnBreak = isOnBreak,
                            onClockInNow = {
                                clockInNote = ""
                                isOnBreak = false
                                attendancePage = AttendancePage.ClockInArea
                            },
                            onBreakClick = { isOnBreak = !isOnBreak },
                            onClockOut = { showClockOutConfirmation = true },
                            onHistoryClick = { attendancePage = AttendancePage.AttendantDetail }
                        )

                        AttendancePage.ClockInArea -> ClockInAreaScreen(
                            onBackClick = { attendancePage = AttendancePage.Overview },
                            onSelfieToClockIn = { attendancePage = AttendancePage.SelfiePreview }
                        )

                        AttendancePage.SelfiePreview -> SelfiePreviewScreen(
                            onBackClick = { attendancePage = AttendancePage.ClockInArea },
                            onShutterClick = { attendancePage = AttendancePage.ClockInDetail }
                        )

                        AttendancePage.ClockInDetail -> ClockInDetailScreen(
                            note = clockInNote,
                            onNoteChange = { clockInNote = it },
                            onBackClick = { attendancePage = AttendancePage.SelfiePreview },
                            onRetakePhoto = { attendancePage = AttendancePage.SelfiePreview },
                            onClockIn = { showClockInSuccess = true }
                        )

                        AttendancePage.AttendantDetail -> AttendantDetailScreen(
                            onBackClick = { attendancePage = AttendancePage.Overview },
                            onExportClick = { showHistoryExportSuccess = true }
                        )
                    }

                    MainDestination.Task -> when (taskPage) {
                        TaskPage.Overview -> TaskOverviewScreen(
                            tasks = tasks,
                            selectedFilter = selectedTaskFilter,
                            onFilterSelected = { selectedTaskFilter = it },
                            onCreateTask = { taskPage = TaskPage.Create },
                            onTaskClick = { task ->
                                selectedTask = task
                                taskPage = TaskPage.Detail
                            }
                        )

                        TaskPage.Create -> CreateTaskScreen(
                            onBackClick = { taskPage = TaskPage.Overview },
                            onSubmitDraft = { draft ->
                                pendingTaskDraft = draft
                                showTaskCreateConfirmation = true
                            }
                        )

                        TaskPage.Detail -> selectedTask?.let { task ->
                            TaskDetailScreen(
                                task = task,
                                onBackClick = {
                                    selectedTask = null
                                    taskPage = TaskPage.Overview
                                },
                                onAddComment = { comment ->
                                    val updatedTask = task.copy(
                                        comments = task.commentItems.size + 1,
                                        commentItems = task.commentItems + comment
                                    )
                                    tasks = tasks.map { item ->
                                        if (item === task) updatedTask else item
                                    }
                                    selectedTask = updatedTask
                                }
                            )
                        } ?: run {
                            taskPage = TaskPage.Overview
                        }
                    }

                    MainDestination.Leave -> when (leavePage) {
                        LeavePage.Summary -> LeaveSummaryScreen(
                            leaveRequests = leaveRequests,
                            selectedFilter = selectedLeaveFilter,
                            onFilterSelected = { selectedLeaveFilter = it },
                            onSubmitLeave = { leavePage = LeavePage.Submit }
                        )

                        LeavePage.Submit -> LeaveSubmissionScreen(
                            onBackClick = { leavePage = LeavePage.Summary },
                            onSubmitDraft = { draft ->
                                pendingLeaveDraft = draft
                                showLeaveConfirmation = true
                            }
                        )
                    }

                    MainDestination.Expense -> when (expensePage) {
                        ExpensePage.Summary -> ExpenseSummaryScreen(
                            expenseRequests = expenseRequests,
                            selectedFilter = selectedExpenseFilter,
                            onFilterSelected = { selectedExpenseFilter = it },
                            onSubmitExpense = { expensePage = ExpensePage.Submit }
                        )

                        ExpensePage.Submit -> ExpenseSubmissionScreen(
                            onBackClick = { expensePage = ExpensePage.Summary },
                            onSubmitDraft = { draft ->
                                pendingExpenseDraft = draft
                                showExpenseConfirmation = true
                            }
                        )
                    }

                    MainDestination.Home -> HomeContent(
                        onMessagesClick = onMessagesClick,
                        onNotificationsClick = onNotificationsClick,
                        onProfileClick = onProfileClick
                    )
                }
            }
            if (
                (selectedDestination != MainDestination.Calendar || attendancePage == AttendancePage.Overview) &&
                (selectedDestination != MainDestination.Task || taskPage == TaskPage.Overview) &&
                (selectedDestination != MainDestination.Leave || leavePage == LeavePage.Summary) &&
                (selectedDestination != MainDestination.Expense || expensePage == ExpensePage.Summary)
            ) {
                MainBottomNavigation(
                    selectedDestination = selectedDestination,
                    onDestinationSelected = { destination ->
                        attendancePage = AttendancePage.Overview
                        taskPage = TaskPage.Overview
                        leavePage = LeavePage.Summary
                        expensePage = ExpensePage.Summary
                        selectedExpenseFilter = ExpenseFilter.Review
                        selectedTask = null
                        selectedDestination = destination
                    }
                )
            }
        }

        when {
            showExpenseSuccess -> ExpenseSubmittedSuccessBottomSheet(
                onDismiss = {
                    showExpenseSuccess = false
                    expensePage = ExpensePage.Summary
                    selectedExpenseFilter = ExpenseFilter.Review
                },
                onViewExpenseHistory = {
                    showExpenseSuccess = false
                    expensePage = ExpensePage.Summary
                    selectedExpenseFilter = ExpenseFilter.Review
                }
            )

            showExpenseConfirmation -> ExpenseSubmitConfirmationBottomSheet(
                onDismiss = { showExpenseConfirmation = false },
                onConfirm = {
                    pendingExpenseDraft?.let { draft ->
                        expenseRequests = listOf(
                            ExpenseRequest(
                                id = "expense-review-${System.currentTimeMillis()}",
                                submittedDateLabel = "03 December 2026",
                                typeLabel = draft.category,
                                totalExpenseLabel = draft.amountLabel,
                                status = ExpenseStatus.Review,
                                transactionDateLabel = draft.transactionDateLabel,
                                description = draft.description,
                                receiptUri = draft.receiptUri
                            )
                        ) + expenseRequests
                    }
                    pendingExpenseDraft = null
                    showExpenseConfirmation = false
                    showExpenseSuccess = true
                }
            )

            showLeaveSuccess -> LeaveSubmittedSuccessBottomSheet(
                onDismiss = {
                    showLeaveSuccess = false
                    leavePage = LeavePage.Summary
                },
                onViewExpenseHistory = {
                    showLeaveSuccess = false
                    leavePage = LeavePage.Summary
                    selectedLeaveFilter = LeaveFilter.Review
                }
            )

            showLeaveConfirmation -> LeaveSubmitConfirmationBottomSheet(
                onDismiss = { showLeaveConfirmation = false },
                onConfirm = {
                    pendingLeaveDraft?.let { draft ->
                        leaveRequests = listOf(
                            LeaveRequest(
                                id = "leave-review-${System.currentTimeMillis()}",
                                submittedDateLabel = "03 December 2026",
                                leavePeriodLabel = draft.leavePeriodLabel,
                                durationLabel = draft.durationLabel,
                                status = LeaveStatus.Review,
                                category = draft.category,
                                delegation = draft.delegation,
                                emergencyContact = "${draft.contactCountry} ${draft.emergencyContact}",
                                description = draft.description
                            )
                        ) + leaveRequests
                    }
                    pendingLeaveDraft = null
                    showLeaveConfirmation = false
                    showLeaveSuccess = true
                }
            )

            showTaskCreateSuccess -> TaskCreatedSuccessBottomSheet(
                onDismiss = {
                    showTaskCreateSuccess = false
                    taskPage = TaskPage.Overview
                },
                onViewTaskManagement = {
                    showTaskCreateSuccess = false
                    taskPage = TaskPage.Overview
                    selectedTaskFilter = TaskFilter.ToDo
                }
            )

            showTaskCreateConfirmation -> CreateTaskConfirmationBottomSheet(
                onDismiss = {
                    showTaskCreateConfirmation = false
                    pendingTaskDraft = null
                },
                onConfirm = {
                    pendingTaskDraft?.let { draft ->
                        tasks = listOf(
                            TaskItem(
                                title = draft.title,
                                stage = TaskStage.ToDo,
                                priority = draft.priority.ifBlank { "Medium" },
                                deadline = "No due date",
                                comments = 0,
                                participantLabels = emptyList(),
                                description = draft.description,
                                assignee = draft.assignee,
                                difficulty = draft.difficulty,
                                attachmentUris = draft.attachmentUris
                            )
                        ) + tasks
                    }
                    pendingTaskDraft = null
                    showTaskCreateConfirmation = false
                    showTaskCreateSuccess = true
                }
            )

            showClockOutSuccess -> ClockOutSuccessBottomSheet(
                onDismiss = {
                    showClockOutSuccess = false
                    attendancePage = AttendancePage.Overview
                }
            )

            showClockOutConfirmation -> ClockOutConfirmationBottomSheet(
                onDismiss = { showClockOutConfirmation = false },
                onConfirm = {
                    showClockOutConfirmation = false
                    isClockedIn = false
                    isOnBreak = false
                    isClockedOutToday = true
                    showClockOutSuccess = true
                }
            )

            showHistoryExportSuccess -> ExportSuccessBottomSheet(
                onDismiss = { showHistoryExportSuccess = false }
            )

            showClockInSuccess -> ClockInSuccessBottomSheet(
                onDismiss = { showClockInSuccess = false },
                onGoToClockInPage = {
                    showClockInSuccess = false
                    isClockedIn = true
                    isClockedOutToday = false
                    isOnBreak = false
                    clockInNote = ""
                    attendancePage = AttendancePage.Overview
                }
            )

            showWelcome -> WelcomeBottomSheet(
                onExplore = { showWelcome = false },
                onSetUpProfile = {
                    showWelcome = false
                    context.startActivity(android.content.Intent(context, ProfileActivity::class.java))
                },
                onDismiss = { showWelcome = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseSubmitConfirmationBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskSheetIconTile(R.drawable.expense)
            Spacer(Modifier.height(22.dp))
            Text("Ready to Submit?", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Double-check your expense details to ensure everything is correct. Do you want to proceed?",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            HomeGradientButton(text = "Yes, Submit", onClick = onConfirm, labelFontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
            ) { Text("No, Let me check", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseSubmittedSuccessBottomSheet(
    onDismiss: () -> Unit,
    onViewExpenseHistory: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskSheetIconTile(R.drawable.done)
            Spacer(Modifier.height(22.dp))
            Text("Expense Submitted!", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Your expense report is in! You’ll receive your reimbursement with your payroll.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            HomeGradientButton(text = "View Expense History", onClick = onViewExpenseHistory, labelFontSize = 15.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaveSubmitConfirmationBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskSheetIconTile(R.drawable.star)
            Spacer(Modifier.height(22.dp))
            Text("Submit Leave", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Please review your leave information before submitting it for approval.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            HomeGradientButton(text = "Yes, Submit", onClick = onConfirm, labelFontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
            ) { Text("No, Let me check", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaveSubmittedSuccessBottomSheet(
    onDismiss: () -> Unit,
    onViewExpenseHistory: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskSheetIconTile(R.drawable.done)
            Spacer(Modifier.height(22.dp))
            Text("Leave Submitted!", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                "Your leave request has been submitted successfully and is waiting for review.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            HomeGradientButton(text = "View Expense History", onClick = onViewExpenseHistory, labelFontSize = 15.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateTaskConfirmationBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskSheetIconTile(R.drawable.check_list)
            Spacer(Modifier.height(22.dp))
            Text("Create New Task", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Double-check the task details before creating it. You can still make changes after reviewing this form.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            HomeGradientButton(text = "Yes, Proceed Now", onClick = onConfirm, labelFontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
            ) {
                Text("No, Let me check", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskCreatedSuccessBottomSheet(
    onDismiss: () -> Unit,
    onViewTaskManagement: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaskSheetIconTile(R.drawable.done)
            Spacer(Modifier.height(22.dp))
            Text("Task Has Been Created!", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Your task has been created successfully. You can now manage it from your task list.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            HomeGradientButton(
                text = "View Task Management",
                onClick = onViewTaskManagement,
                labelFontSize = 15.sp
            )
        }
    }
}

@Composable
private fun TaskSheetIconTile(iconRes: Int) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .background(Brush.verticalGradient(listOf(Purple500, Purple600)), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(42.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
        )
    }
}

@Composable
private fun HomeContent(
    onMessagesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    meetings: List<HomeMeeting> = seededHomeMeetings,
    tasks: List<HomeTaskSummary> = seededHomeTasks
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            HomeHeader(
                onMessagesClick = onMessagesClick,
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .background(Purple25)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            WorkSummaryCard()
            Spacer(modifier = Modifier.height(16.dp))
            if (meetings.isEmpty()) {
                EmptyStateCard(
                    title = "Today Meeting",
                    subtitle = "Your schedule for the day",
                    message = "No Meeting Available",
                    description = "It looks like you don’t have any meetings scheduled at the moment.\nThis space will be updated as new meetings are added!",
                    illustration = { MeetingIllustration() }
                )
            } else {
                TodayMeetingSection(meetings)
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (tasks.isEmpty()) {
                EmptyStateCard(
                    title = "Today Task",
                    subtitle = "The tasks assigned to you for today",
                    message = "No Tasks Assigned",
                    description = "It looks like you don’t have any tasks assigned right now. Don’t worry, this space will be updated as new tasks become available.",
                    illustration = { TaskIllustration() }
                )
            } else {
                TodayTaskSection(tasks)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TodayMeetingSection(meetings: List<HomeMeeting>) {
    HomeSectionCard(
        title = "Today Meeting",
        subtitle = "Your schedule for the day",
        count = meetings.size
    ) {
        meetings.forEachIndexed { index, meeting ->
            if (index > 0) Spacer(Modifier.height(10.dp))
            MeetingScheduleRow(meeting)
        }
    }
}

@Composable
private fun TodayTaskSection(tasks: List<HomeTaskSummary>) {
    HomeSectionCard(
        title = "Today Task",
        subtitle = "The tasks assigned to you for today",
        count = tasks.size
    ) {
        tasks.forEachIndexed { index, task ->
            if (index > 0) Spacer(Modifier.height(10.dp))
            TodayTaskCard(task)
        }
    }
}

@Composable
private fun HomeSectionCard(
    title: String,
    subtitle: String,
    count: Int,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = Gray900, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Purple100, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    color = Purple600,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    style = androidx.compose.ui.text.TextStyle(
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                    )
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = Gray500, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun MeetingScheduleRow(meeting: HomeMeeting) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Purple25)
            .border(1.dp, Purple100, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Purple600, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.meeting),
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = meeting.title,
                modifier = Modifier.weight(1f),
                color = Gray900,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.time),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(meeting.timeLabel, color = Gray500, fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ParticipantStack(
                initials = meeting.participantInitials,
                extraParticipants = meeting.extraParticipants,
                avatarSize = 26.dp,
                textSize = 8.sp
            )
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Purple600)
                    .padding(horizontal = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Join Meet", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TodayTaskCard(task: HomeTaskSummary) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Gray200, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Purple600, CircleShape),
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
                modifier = Modifier.weight(1f),
                color = Gray900,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            HomeTaskBadge(
                label = task.stageLabel,
                iconRes = R.drawable.in_progress,
                background = Color(0xFFF2F4F7),
                contentColor = Gray600
            )
            HomeTaskBadge(
                label = task.priorityLabel,
                iconRes = R.drawable.flag,
                background = Color(0xFFF04438),
                contentColor = Color.White
            )
        }
        Spacer(Modifier.height(13.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(Gray200)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(task.progress.coerceIn(0f, 1f))
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Purple600)
            )
        }
        Spacer(Modifier.height(13.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ParticipantStack(
                initials = task.participantInitials,
                avatarSize = 26.dp,
                textSize = 9.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HomeMetadataPill(
                    iconRes = R.drawable.calendar,
                    label = task.dueLabel
                )
                HomeMetadataPill(
                    iconRes = R.drawable.message,
                    label = task.commentCount.toString()
                )
            }
        }
    }
}

@Composable
private fun HomeTaskBadge(
    label: String,
    iconRes: Int,
    background: Color,
    contentColor: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(11.dp),
            colorFilter = ColorFilter.tint(contentColor)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, color = contentColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ParticipantStack(
    initials: List<String>,
    extraParticipants: Int = 0,
    avatarSize: androidx.compose.ui.unit.Dp = 24.dp,
    textSize: androidx.compose.ui.unit.TextUnit = 8.sp
) {
    Row {
        initials.take(3).forEachIndexed { index, label ->
            val avatarColor = listOf(Purple300, Purple500, Color(0xFF7F56D9))[index]
            Box(
                modifier = Modifier
                    .offset(x = (-index * 6).dp)
                    .size(avatarSize)
                    .background(avatarColor, CircleShape)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(label.take(2), color = Color.White, fontSize = textSize, fontWeight = FontWeight.Bold)
            }
        }
        if (extraParticipants > 0) {
            Box(
                modifier = Modifier
                    .offset(x = (-(initials.take(3).size) * 6).dp)
                    .size(avatarSize)
                    .background(Purple100, CircleShape)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "+$extraParticipants",
                    color = Purple600,
                    fontSize = textSize,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HomeMetadataPill(iconRes: Int, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Gray200, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            colorFilter = ColorFilter.tint(Gray500)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, color = Gray600, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun HomeHeader(
    onMessagesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(Purple100, CircleShape)
                .clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.person),
                contentDescription = "Open profile",
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Tonald Drump", color = Gray900, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(7.dp))
                Image(
                    painter = painterResource(R.drawable.tick),
                    contentDescription = "Verified account",
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(text = "Junior Full Stack Developer", color = Purple500, fontSize = 14.sp)
        }
        HeaderAction(
            iconRes = R.drawable.message,
            contentDescription = "Messages",
            onClick = onMessagesClick
        )
        Spacer(modifier = Modifier.width(10.dp))
        HeaderAction(
            iconRes = R.drawable.notification,
            contentDescription = "Notifications",
            onClick = onNotificationsClick
        )
    }
}

@Composable
private fun HeaderAction(
    iconRes: Int,
    contentDescription: String,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .background(Purple100, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun WorkSummaryCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(128.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(Brush.horizontalGradient(listOf(Purple500, Purple600)))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(.64f)
                .offset(y = 2.dp)
        ) {
            Text(text = "My Work Summary", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Today task & presence activity",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
        }
        SummaryCameraIllustration(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 12.dp)
                .size(width = 142.dp, height = 122.dp)
        )
    }
}

@Composable
private fun SummaryCameraIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val bodyLeft = size.width * .30f
        val bodyTop = size.height * .40f
        val bodyWidth = size.width * .56f
        val bodyHeight = size.height * .30f
        val white = Color.White

        drawCircle(
            color = white.copy(alpha = .18f),
            radius = size.minDimension * .40f,
            center = Offset(size.width * .72f, size.height * .50f)
        )
        drawRoundRect(
            color = white.copy(alpha = .92f),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(13f, 13f)
        )
        drawRoundRect(
            color = white.copy(alpha = .82f),
            topLeft = Offset(bodyLeft + bodyWidth * .12f, bodyTop - bodyHeight * .16f),
            size = Size(bodyWidth * .22f, bodyHeight * .20f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
        )
        drawCircle(
            color = Purple600.copy(alpha = .75f),
            radius = bodyHeight * .27f,
            center = Offset(bodyLeft + bodyWidth * .53f, bodyTop + bodyHeight * .52f)
        )
        drawCircle(
            color = Gray900.copy(alpha = .82f),
            radius = bodyHeight * .16f,
            center = Offset(bodyLeft + bodyWidth * .53f, bodyTop + bodyHeight * .52f)
        )
        drawLine(
            color = white.copy(alpha = .86f),
            start = Offset(size.width * .10f, size.height * .30f),
            end = Offset(size.width * .10f, size.height * .50f),
            strokeWidth = 4f
        )
        drawLine(
            color = white.copy(alpha = .86f),
            start = Offset(size.width * .02f, size.height * .40f),
            end = Offset(size.width * .18f, size.height * .40f),
            strokeWidth = 4f
        )
        drawLine(
            color = white.copy(alpha = .88f),
            start = Offset(size.width * .27f, size.height * .14f),
            end = Offset(size.width * .27f, size.height * .29f),
            strokeWidth = 3f
        )
        drawLine(
            color = white.copy(alpha = .88f),
            start = Offset(size.width * .21f, size.height * .215f),
            end = Offset(size.width * .33f, size.height * .215f),
            strokeWidth = 3f
        )
        drawLine(
            color = white.copy(alpha = .86f),
            start = Offset(size.width * .84f, size.height * .14f),
            end = Offset(size.width * .84f, size.height * .25f),
            strokeWidth = 3f
        )
        drawLine(
            color = white.copy(alpha = .86f),
            start = Offset(size.width * .79f, size.height * .195f),
            end = Offset(size.width * .89f, size.height * .195f),
            strokeWidth = 3f
        )
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String,
    message: String,
    description: String,
    illustration: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, modifier = Modifier.fillMaxWidth(), color = Gray900, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = subtitle, modifier = Modifier.fillMaxWidth(), color = Gray500, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(20.dp))
        illustration()
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = message, color = Gray900, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(7.dp))
        Text(text = description, color = Gray400, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun MeetingIllustration() {
    Canvas(modifier = Modifier.size(width = 180.dp, height = 124.dp)) {
        val cardColor = Purple100.copy(alpha = .75f)
        val columnStep = size.width / 3f
        val rowStep = size.height / 2f
        val tileWidth = columnStep - 7f
        val tileHeight = rowStep - 7f

        repeat(2) { row ->
            repeat(3) { column ->
                val left = column * columnStep + 4f
                val top = row * rowStep + 4f
                drawRoundRect(
                    color = cardColor,
                    topLeft = Offset(left, top),
                    size = Size(tileWidth, tileHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
                )
                drawCircle(Purple300, radius = 7f, center = Offset(left + tileWidth / 2f, top + tileHeight * .35f))
                drawRoundRect(
                    color = Purple300,
                    topLeft = Offset(left + tileWidth * .28f, top + tileHeight * .56f),
                    size = Size(tileWidth * .44f, tileHeight * .23f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                )
            }
        }
    }
}

@Composable
private fun TaskIllustration() {
    Box(modifier = Modifier.size(width = 190.dp, height = 115.dp)) {
        Image(
            painter = painterResource(R.drawable.docs),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(y = 16.dp)
                .size(width = 88.dp, height = 83.dp)
        )
        Image(
            painter = painterResource(R.drawable.docs),
            contentDescription = "Task documents",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 88.dp, height = 83.dp)
        )
        Image(
            painter = painterResource(R.drawable.docs),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(y = 16.dp)
                .size(width = 88.dp, height = 83.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WelcomeBottomSheet(
    onExplore: () -> Unit,
    onSetUpProfile: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WelcomeIllustration()
            Spacer(modifier = Modifier.height(27.dp))
            Text(text = "Welcome To Work Mate!", color = Gray900, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "To enhance your user experience, please set up your\nprofile first. This will help us tailor the app to your needs\nand ensure you get the most out of our features.",
                color = Gray600,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(26.dp))
            HomeGradientButton(text = "Set Up My Profile", onClick = onSetUpProfile)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onExplore,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
            ) {
                Text(text = "Explore The App First", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockOutConfirmationBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ClockOutIconTile()
            Spacer(Modifier.height(22.dp))
            Text("Confirm Clockout", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Once you clock out, you won’t be able to edit this\ntime. Please double-check your hours before\nproceeding.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClockOutMetric("Today", "08:00:00 Hrs", Modifier.weight(1f))
                ClockOutMetric("Overtime", "00:00:00 Hrs", Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            HomeGradientButton(text = "Yes, Clock Out", onClick = onConfirm, labelFontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
            ) {
                Text("No, Let me check", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ClockOutIconTile() {
    Box(
        modifier = Modifier
            .size(80.dp)
            .background(Brush.verticalGradient(listOf(Purple500, Purple600)), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.time),
            contentDescription = null,
            modifier = Modifier.size(42.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
        )
    }
}

@Composable
private fun ClockOutMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, Gray200, RoundedCornerShape(9.dp))
            .background(Color(0xFFFCFCFD))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.time),
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(label, color = Gray600, fontSize = 12.sp)
        }
        Spacer(Modifier.height(7.dp))
        Text(value, color = Gray900, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockOutSuccessBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ClockOutIconTile()
            Spacer(Modifier.height(22.dp))
            Text("Clockout Successful!", color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "You’ve officially clocked out for the day. Thank you\nfor your hard work! Time to relax and enjoy your\nbreak.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            HomeGradientButton(text = "Close Message", onClick = onDismiss, labelFontSize = 16.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockInSuccessBottomSheet(
    onDismiss: () -> Unit,
    onGoToClockInPage: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Brush.verticalGradient(listOf(Purple500, Purple600)), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(22.dp))
            Text("Clock-In Successful!", color = Gray900, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your clock-in has been recorded successfully. Have a productive day!",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            HomeGradientButton(text = "Go To Clock In Page", onClick = onGoToClockInPage)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportSuccessBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .52f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Brush.verticalGradient(listOf(Purple500, Purple600)), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.export),
                    contentDescription = null,
                    modifier = Modifier.size(42.dp)
                )
            }
            Spacer(Modifier.height(22.dp))
            Text("Export As PDF Successful!", color = Gray900, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your clock-in data has been exported as a PDF.\nYou can now download it.",
                color = Gray600,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            HomeGradientButton(text = "Close Message", onClick = onDismiss, labelFontSize = 16.sp)
        }
    }
}

@Composable
private fun WelcomeIllustration() {
    Box(
        modifier = Modifier
            .size(82.dp)
            .shadow(6.dp, RoundedCornerShape(15.dp), clip = false)
            .background(Brush.verticalGradient(listOf(Purple500, Purple600)), RoundedCornerShape(15.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(49.dp)) {
            drawCircle(Color.White, radius = 16f, center = Offset(size.width / 2f, size.height * .33f))
            drawRoundRect(Color.White, Offset(size.width * .20f, size.height * .52f), Size(size.width * .60f, size.height * .32f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
            drawCircle(Purple500, radius = 4f, center = Offset(size.width / 2f, size.height * .32f))
            drawRoundRect(Purple500, Offset(size.width * .38f, size.height * .59f), Size(size.width * .24f, size.height * .07f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
        }
    }
}

@Composable
private fun HomeGradientButton(
    text: String,
    onClick: () -> Unit,
    labelFontSize: androidx.compose.ui.unit.TextUnit = 13.sp
) {
    val shape = RoundedCornerShape(25.dp)
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Purple500, Purple600)), shape),
            contentAlignment = Alignment.Center
        ) { Text(text = text, fontWeight = FontWeight.SemiBold, fontSize = labelFontSize) }
    }
}
