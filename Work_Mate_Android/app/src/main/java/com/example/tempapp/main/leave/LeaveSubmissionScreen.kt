package com.example.tempapp.main.leave

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tempapp.R
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray400
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray600
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Purple600
import java.util.Calendar

private enum class LeaveSelectorKind { Category, Duration, Delegation }

private val leaveCategories = listOf(
    "Sick Leave",
    "Annual Leave/Vacation Leave",
    "Maternity/Paternity Leave",
    "Bereavement Leave",
    "Personal Leave",
    "Jury Duty Leave",
    "Compassionate Leave"
)

private val delegationOptions = listOf(
    "Jeane - UX Writer",
    "Alpheas - UI Designer",
    "John - UX Designer",
    "Alicia - Jr Product Manager",
    "Claudia - UI Designer",
    "Option 4",
    "Option 4"
)

@Composable
fun LeaveSubmissionScreen(
    onBackClick: () -> Unit,
    onSubmitDraft: (LeaveDraft) -> Unit
) {
    var category by rememberSaveable { mutableStateOf("") }
    var delegation by rememberSaveable { mutableStateOf("") }
    var emergencyContact by rememberSaveable { mutableStateOf("+62 82150005000") }
    var description by rememberSaveable { mutableStateOf("") }
    var rangeStartDay by rememberSaveable { mutableIntStateOf(0) }
    var rangeEndDay by rememberSaveable { mutableIntStateOf(0) }
    var activeSelector by rememberSaveable { mutableStateOf<LeaveSelectorKind?>(null) }
    var showRequiredHint by rememberSaveable { mutableStateOf(false) }

    val hasRange = rangeStartDay > 0 && rangeEndDay > 0
    val periodLabel = if (hasRange) formatRange(rangeStartDay, rangeEndDay) else ""
    val durationLabel = if (hasRange) "${(rangeEndDay - rangeStartDay).coerceAtLeast(1)} Days" else ""
    val canSubmit = category.isNotBlank() && delegation.isNotBlank() && hasRange

    Box(Modifier.fillMaxSize().background(Purple25)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (activeSelector != null) Modifier.blur(7.dp) else Modifier)
        ) {
            LeaveSubmissionTopBar(onBackClick)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .padding(bottom = 106.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Text("Fill Leave Information", color = Gray900, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Information about leave details", color = Gray500, fontSize = 12.sp)
                    Spacer(Modifier.height(20.dp))
                    LeaveSelectorField("Leave Category", category, "Select leave category", R.drawable.status) {
                        activeSelector = LeaveSelectorKind.Category
                    }
                    Spacer(Modifier.height(17.dp))
                    LeaveSelectorField("Leave Duration", periodLabel, "Select leave duration", R.drawable.calendar) {
                        activeSelector = LeaveSelectorKind.Duration
                    }
                    if (hasRange) {
                        Spacer(Modifier.height(6.dp))
                        Text(durationLabel, color = Purple500, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(17.dp))
                    LeaveSelectorField("Task Delegation", delegation, "Select task delegation", R.drawable.person) {
                        activeSelector = LeaveSelectorKind.Delegation
                    }
                    Spacer(Modifier.height(17.dp))
                    LeaveEmergencyContactField(emergencyContact, onValueChange = { emergencyContact = it })
                    Spacer(Modifier.height(17.dp))
                    LeaveDescriptionField(description, onValueChange = { description = it })
                    if (showRequiredHint && !canSubmit) {
                        Spacer(Modifier.height(10.dp))
                        Text("Please complete leave category, duration, and task delegation.", color = Color(0xFFD92D20), fontSize = 12.sp)
                    }
                }
            }
        }
        LeaveSubmitActionBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            enabled = canSubmit,
            onClick = {
                if (!canSubmit) {
                    showRequiredHint = true
                } else {
                    onSubmitDraft(
                        LeaveDraft(
                            category = category,
                            leavePeriodLabel = periodLabel,
                            durationLabel = durationLabel,
                            delegation = delegation,
                            contactCountry = "INA",
                            emergencyContact = emergencyContact,
                            description = description
                        )
                    )
                }
            }
        )

        when (activeSelector) {
            LeaveSelectorKind.Category -> LeaveSelectionSheet(
                title = "Leave Category",
                subtitle = "Select leave category",
                options = leaveCategories,
                selectedValue = category,
                onDismiss = { activeSelector = null },
                onConfirm = { category = it; activeSelector = null }
            )
            LeaveSelectorKind.Delegation -> LeaveSelectionSheet(
                title = "Select Task Delegation",
                subtitle = "Select task delegation",
                options = delegationOptions,
                selectedValue = delegation,
                onDismiss = { activeSelector = null },
                onConfirm = { delegation = it; activeSelector = null }
            )
            LeaveSelectorKind.Duration -> LeaveDurationSheet(
                initialStartDay = rangeStartDay,
                initialEndDay = rangeEndDay,
                onDismiss = { activeSelector = null },
                onConfirm = { startDay, endDay ->
                    rangeStartDay = startDay
                    rangeEndDay = endDay
                    activeSelector = null
                }
            )
            null -> Unit
        }
    }
}

@Composable
private fun LeaveSubmissionTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(36.dp)
                .clip(CircleShape)
                .background(Purple25)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = Purple500, fontSize = 33.sp, modifier = Modifier.padding(bottom = 5.dp))
        }
        Text("Submit Leave", modifier = Modifier.align(Alignment.Center), color = Gray900, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun LeaveSelectorField(label: String, value: String, placeholder: String, icon: Int, onClick: () -> Unit) {
    Text(label, color = Gray600, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, Gray400, RoundedCornerShape(9.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.Image(painterResource(icon), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(Purple500))
        Spacer(Modifier.width(10.dp))
        Text(value.ifBlank { placeholder }, Modifier.weight(1f), color = if (value.isBlank()) Gray600 else Gray900, fontSize = 14.sp)
        Text("⌄", color = Purple500, fontSize = 22.sp)
    }
}

@Composable
private fun LeaveEmergencyContactField(value: String, onValueChange: (String) -> Unit) {
    Text("Emergency Contact During Leave Period", color = Gray600, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, Gray400, RoundedCornerShape(9.dp))
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.padding(start = 13.dp, end = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("INA", color = Gray900, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("⌄", color = Purple500, fontSize = 18.sp)
        }
        Box(Modifier.height(28.dp).width(1.dp).background(Gray200))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            placeholder = { Text("Phone number", fontSize = 14.sp) },
            leadingIcon = null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = Purple500
            ),
            textStyle = androidx.compose.ui.text.TextStyle(color = Gray900, fontSize = 14.sp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )
    }
}

@Composable
private fun LeaveDescriptionField(value: String, onValueChange: (String) -> Unit) {
    Text("Leave Description", color = Gray600, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().height(104.dp),
        placeholder = { Text("Write your leave description", color = Gray400, fontSize = 14.sp) },
        leadingIcon = null,
        singleLine = false,
        maxLines = 4,
        shape = RoundedCornerShape(9.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple500,
            unfocusedBorderColor = Gray400,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Purple500
        ),
        textStyle = androidx.compose.ui.text.TextStyle(color = Gray900, fontSize = 14.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
    )
}

@Composable
private fun LeaveSubmitActionBar(modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(27.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(Color.White)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = shape,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Purple100, contentColor = Color.White, disabledContentColor = Color.White)
        ) {
            Box(
                Modifier.fillMaxSize().background(if (enabled) Brush.horizontalGradient(listOf(Purple500, Purple600)) else Brush.horizontalGradient(listOf(Purple100, Purple100)), shape),
                contentAlignment = Alignment.Center
            ) { Text("Submit Now", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaveSelectionSheet(
    title: String,
    subtitle: String,
    options: List<String>,
    selectedValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialSelectionKey = remember(title, selectedValue) {
        options.indexOf(selectedValue).takeIf { it >= 0 }?.let { "$it:${options[it]}" }.orEmpty()
    }
    var draftSelection by remember(title, selectedValue) { mutableStateOf(initialSelectionKey) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Color.White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), dragHandle = null, scrimColor = Color.Black.copy(alpha = .52f)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp).navigationBarsPadding()) {
            Text(title, color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Gray500, fontSize = 14.sp)
            Spacer(Modifier.height(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEachIndexed { index, option ->
                    LeaveOptionRow(option, draftSelection == "$index:$option") { draftSelection = "$index:$option" }
                }
            }
            Spacer(Modifier.height(28.dp))
            LeaveSheetActions(onDismiss, enabled = draftSelection.isNotBlank()) {
                onConfirm(draftSelection.substringAfter(':'))
            }
        }
    }
}

@Composable
private fun LeaveOptionRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(9.dp)).border(1.dp, if (selected) Purple500 else Gray400, RoundedCornerShape(9.dp)).background(if (selected) Purple25 else Color.White).clickable(onClick = onClick).padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, Modifier.weight(1f), color = Gray900, fontSize = 14.sp)
        Box(Modifier.size(22.dp).clip(CircleShape).background(if (selected) Purple500 else Color.White).border(if (selected) 0.dp else 1.dp, if (selected) Purple500 else Gray400, CircleShape), contentAlignment = Alignment.Center) {
            if (selected) Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaveDurationSheet(initialStartDay: Int, initialEndDay: Int, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    // The default range mirrors the Figma prototype. It is only committed after Submit Date.
    var draftStart by remember(initialStartDay) { mutableIntStateOf(initialStartDay.takeIf { it > 0 } ?: 11) }
    var draftEnd by remember(initialEndDay) { mutableIntStateOf(initialEndDay.takeIf { it > 0 } ?: 13) }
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
                .padding(horizontal = 28.dp, vertical = 30.dp)
                .navigationBarsPadding()
        ) {
            Text("Leave Duration", color = Gray900, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Select Leave Duration", color = Gray500, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(25.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("‹", color = Purple500, fontSize = 32.sp, lineHeight = 27.sp)
                Text("November 2024", color = Gray900, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("›", color = Purple500, fontSize = 32.sp, lineHeight = 27.sp)
            }
            Spacer(Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { weekday ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(39.dp)
                            .background(Gray200),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(weekday, color = Gray900, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // This six-row grid includes the muted days around November, matching the Figma calendar.
            Column {
                (0 until 6).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        (0 until 7).forEach { dayOfWeek ->
                            val gridIndex = week * 7 + dayOfWeek
                            val day = gridIndex - 5
                            val label = when {
                                day <= 0 -> (30 + day).toString()
                                day <= 30 -> day.toString()
                                else -> (day - 31).toString()
                            }
                            LeaveCalendarDay(
                                modifier = Modifier.weight(1f),
                                day = day,
                                label = label,
                                start = draftStart,
                                end = draftEnd,
                                enabled = day in 1..30,
                                onClick = {
                                    if (draftStart == 0 || draftEnd != 0) {
                                        draftStart = day
                                        draftEnd = 0
                                    } else if (day < draftStart) {
                                        draftEnd = draftStart
                                        draftStart = day
                                    } else {
                                        draftEnd = day
                                    }
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            LeaveDurationActions(
                onDismiss = onDismiss,
                onConfirm = { onConfirm(draftStart, draftEnd) }
            )
        }
    }
}

@Composable
private fun LeaveCalendarDay(
    modifier: Modifier,
    day: Int,
    label: String,
    start: Int,
    end: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val isEndpoint = enabled && (day == start || day == end)
    val inRange = enabled && start > 0 && end > 0 && day in start..end
    Box(
        modifier = modifier
            .height(39.dp)
            .background(if (inRange) Purple100 else Color.Transparent)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(39.dp)
                .clip(CircleShape)
                .background(if (isEndpoint) Purple500 else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = when {
                    isEndpoint -> Color.White
                    enabled -> Gray900
                    else -> Gray400
                },
                fontSize = 14.sp,
                fontWeight = if (isEndpoint) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun LeaveDurationActions(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = shape,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Purple500, Purple600)), shape),
                contentAlignment = Alignment.Center
            ) { Text("Submit Date", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        }
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = shape,
            border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
        ) { Text("Close Message", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun LeaveSheetActions(onDismiss: () -> Unit, enabled: Boolean, confirmText: String = "Select", onConfirm: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(25.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Purple500), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)) { Text("Close Message", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        Button(onClick = onConfirm, enabled = enabled, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(25.dp), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Purple100, contentColor = Color.White, disabledContentColor = Color.White)) {
            Box(Modifier.fillMaxSize().background(if (enabled) Brush.horizontalGradient(listOf(Purple500, Purple600)) else Brush.horizontalGradient(listOf(Purple100, Purple100)), RoundedCornerShape(25.dp)), contentAlignment = Alignment.Center) { Text(confirmText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

private fun formatRange(startDay: Int, endDay: Int): String = "$startDay Nov 2024 - $endDay Nov 2024"
