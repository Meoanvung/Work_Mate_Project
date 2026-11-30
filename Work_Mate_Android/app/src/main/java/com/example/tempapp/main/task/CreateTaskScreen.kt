package com.example.tempapp.main.task

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.tempapp.R
import com.example.tempapp.ui.theme.Error500
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray400
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray600
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple300
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Purple600

private const val MAX_ATTACHMENT_BYTES = 5 * 1024 * 1024L
private const val MAX_ATTACHMENTS = 3

private enum class TaskSelectorKind {
    Assignee,
    Priority,
    Difficulty
}

private data class TaskSelectionOption(
    val value: String
)

private val assigneeOptions = listOf(
    TaskSelectionOption("Ivankov - Sr Front End Developer"),
    TaskSelectionOption("Brahm - Mid Front End Developer"),
    TaskSelectionOption("Alice - Sr Front End Developer"),
    TaskSelectionOption("Jeane - Jr Front End Developer"),
    TaskSelectionOption("Claudia - Jr Front End Developer")
)
private val priorityOptions = listOf(
    TaskSelectionOption("Low"),
    TaskSelectionOption("Medium"),
    TaskSelectionOption("High")
)
private val difficultyOptions = listOf(
    TaskSelectionOption("Very Easy (Less Than a Day)"),
    TaskSelectionOption("Easy (A Day)"),
    TaskSelectionOption("Moderate (3 Days)"),
    TaskSelectionOption("Intermediate (5 Days)"),
    TaskSelectionOption("Advanced (1 Week)")
)

@Composable
fun CreateTaskScreen(
    onBackClick: () -> Unit,
    onSubmitDraft: (CreateTaskDraft) -> Unit
) {
    val context = LocalContext.current
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var assignee by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("") }
    var attachmentUris by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var attachmentError by rememberSaveable { mutableStateOf<String?>(null) }
    var titleError by rememberSaveable { mutableStateOf(false) }
    var activeSelector by rememberSaveable { mutableStateOf<TaskSelectorKind?>(null) }

    val attachmentPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val accepted = mutableListOf<String>()
        var error: String? = null
        uris.forEach { uri ->
            if (attachmentUris.size + accepted.size >= MAX_ATTACHMENTS || uri.toString() in attachmentUris) {
                return@forEach
            }
            when (validateAttachment(context, uri)) {
                AttachmentValidation.Valid -> {
                    try {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // Some document providers grant temporary read access only.
                    }
                    accepted += uri.toString()
                }

                AttachmentValidation.Unsupported -> error = "Only PDF, JPEG, or PNG files are allowed."
                AttachmentValidation.TooLarge -> error = "Each attachment must be 5 MB or smaller."
                AttachmentValidation.Unavailable -> error = "This file could not be read. Please choose another file."
            }
        }
        if (accepted.isNotEmpty()) attachmentUris = attachmentUris + accepted
        attachmentError = error
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Purple25)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (activeSelector != null) Modifier.blur(7.dp) else Modifier)
        ) {
            CreateTaskTopBar(onBackClick)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .padding(bottom = 104.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    AttachmentSection(
                        attachmentUris = attachmentUris,
                        error = attachmentError,
                        onAddAttachment = { attachmentPicker.launch(allowedAttachmentMimeTypes) },
                        onRemoveAttachment = { value ->
                            attachmentUris = attachmentUris.filterNot { it == value }
                            attachmentError = null
                        }
                    )
                    Spacer(Modifier.height(17.dp))
                    TaskTextField(
                        label = "Task Title",
                        value = title,
                        placeholder = "Enter Task Title",
                        isError = titleError,
                        singleLine = true,
                        imeAction = ImeAction.Next,
                        icon = R.drawable.task,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) titleError = false
                        }
                    )
                    Spacer(Modifier.height(15.dp))
                    TaskTextField(
                        label = "Task Description",
                        value = description,
                        placeholder = "Enter Task Description",
                        isError = false,
                        singleLine = false,
                        imeAction = ImeAction.Default,
                        icon = null,
                        onValueChange = { description = it }
                    )
                    Spacer(Modifier.height(15.dp))
                    TaskSelector(
                        label = "Assign To",
                        value = assignee,
                        placeholder = "Select Member",
                        icon = R.drawable.person,
                        onClick = { activeSelector = TaskSelectorKind.Assignee }
                    )
                    Spacer(Modifier.height(15.dp))
                    TaskSelector(
                        label = "Priority",
                        value = priority,
                        placeholder = "Select Priority",
                        icon = R.drawable.flag,
                        onClick = { activeSelector = TaskSelectorKind.Priority }
                    )
                    Spacer(Modifier.height(15.dp))
                    TaskSelector(
                        label = "Difficulty",
                        value = difficulty,
                        placeholder = "Select Difficulty",
                        icon = R.drawable.status,
                        onClick = { activeSelector = TaskSelectorKind.Difficulty }
                    )
                }
            }
        }
        CreateTaskActionBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .then(if (activeSelector != null) Modifier.blur(7.dp) else Modifier),
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else {
                    onSubmitDraft(
                        CreateTaskDraft(
                            title = title.trim(),
                            description = description.trim(),
                            assignee = assignee,
                            priority = priority,
                            difficulty = difficulty,
                            attachmentUris = attachmentUris
                        )
                    )
                }
            }
        )

        activeSelector?.let { selector ->
            val configuration = when (selector) {
                TaskSelectorKind.Assignee -> SelectorSheetConfiguration(
                    title = "Assign To",
                    subtitle = "Who will finish this task",
                    options = assigneeOptions,
                    selectedValue = assignee,
                    onConfirm = { assignee = it }
                )

                TaskSelectorKind.Priority -> SelectorSheetConfiguration(
                    title = "Priority",
                    subtitle = "Select the priority",
                    options = priorityOptions,
                    selectedValue = priority,
                    onConfirm = { priority = it }
                )

                TaskSelectorKind.Difficulty -> SelectorSheetConfiguration(
                    title = "Difficulty",
                    subtitle = "Select the difficulty",
                    options = difficultyOptions,
                    selectedValue = difficulty,
                    onConfirm = { difficulty = it }
                )
            }
            TaskSelectionBottomSheet(
                configuration = configuration,
                onDismiss = { activeSelector = null },
                onConfirm = { value ->
                    configuration.onConfirm(value)
                    activeSelector = null
                }
            )
        }
    }
}

private data class SelectorSheetConfiguration(
    val title: String,
    val subtitle: String,
    val options: List<TaskSelectionOption>,
    val selectedValue: String,
    val onConfirm: (String) -> Unit
)

private val allowedAttachmentMimeTypes = arrayOf(
    "application/pdf",
    "image/jpeg",
    "image/png"
)

private sealed interface AttachmentValidation {
    data object Valid : AttachmentValidation
    data object Unsupported : AttachmentValidation
    data object TooLarge : AttachmentValidation
    data object Unavailable : AttachmentValidation
}

private fun validateAttachment(context: android.content.Context, uri: Uri): AttachmentValidation {
    val resolver = context.contentResolver
    val type = resolver.getType(uri)?.lowercase()
    val extension = attachmentExtension(uri, resolver)
    val acceptedType = type in allowedAttachmentMimeTypes || extension in setOf("pdf", "jpg", "jpeg", "png")
    if (!acceptedType) return AttachmentValidation.Unsupported

    val metadataSize = resolver.query(
        uri,
        arrayOf(OpenableColumns.SIZE),
        null,
        null,
        null
    )?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (cursor.moveToFirst() && column >= 0 && !cursor.isNull(column)) cursor.getLong(column) else null
    }
    val size = metadataSize ?: boundedSize(resolver, uri) ?: return AttachmentValidation.Unavailable
    return if (size > MAX_ATTACHMENT_BYTES) AttachmentValidation.TooLarge else AttachmentValidation.Valid
}

private fun attachmentExtension(uri: Uri, resolver: android.content.ContentResolver): String {
    val name = attachmentName(uri, resolver)
    return name.substringAfterLast('.', "").lowercase()
}

private fun attachmentName(uri: Uri, resolver: android.content.ContentResolver): String =
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
    } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Attachment"

private fun boundedSize(resolver: android.content.ContentResolver, uri: Uri): Long? = runCatching {
    resolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > MAX_ATTACHMENT_BYTES) return@use total
        }
        total
    }
}.getOrNull()

@Composable
private fun CreateTaskTopBar(onBackClick: () -> Unit) {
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
            Canvas(Modifier.size(18.dp)) {
                drawLine(Purple500, Offset(size.width * .65f, size.height * .18f), Offset(size.width * .34f, size.height * .50f), 2.4f, cap = StrokeCap.Round)
                drawLine(Purple500, Offset(size.width * .34f, size.height * .50f), Offset(size.width * .65f, size.height * .82f), 2.4f, cap = StrokeCap.Round)
            }
        }
        Text(
            text = "Create New Task",
            modifier = Modifier.align(Alignment.Center),
            color = Gray900,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun AttachmentSection(
    attachmentUris: List<String>,
    error: String?,
    onAddAttachment: () -> Unit,
    onRemoveAttachment: (String) -> Unit
) {
    Text("Attachment", color = Gray900, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(4.dp))
    Text("Format should be in .pdf .jpeg .png less than 5MB", color = Gray500, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        attachmentUris.forEach { uriValue ->
            AttachmentPreview(
                uriValue = uriValue,
                onRemove = { onRemoveAttachment(uriValue) },
                modifier = Modifier.weight(1f)
            )
        }
        repeat((MAX_ATTACHMENTS - attachmentUris.size).coerceAtLeast(0)) {
            AttachmentSlot(
                onClick = onAddAttachment,
                modifier = Modifier.weight(1f)
            )
        }
    }
    error?.let {
        Spacer(Modifier.height(8.dp))
        Text(it, color = Error500, fontSize = 11.sp)
    }
}

@Composable
private fun AttachmentSlot(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(94.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, Purple300, RoundedCornerShape(9.dp))
            .background(Purple25)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.upload),
            contentDescription = "Add attachment",
            modifier = Modifier.size(22.dp),
            colorFilter = ColorFilter.tint(Purple500)
        )
    }
}

@Composable
private fun AttachmentPreview(uriValue: String, onRemove: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = Uri.parse(uriValue)
    val isImage = context.contentResolver.getType(uri)?.startsWith("image/") == true ||
        attachmentExtension(uri, context.contentResolver) in setOf("jpg", "jpeg", "png")
    Box(modifier = modifier.height(94.dp)) {
        if (isImage) {
            AndroidView(
                factory = { viewContext ->
                    ImageView(viewContext).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setImageURI(uri)
                    }
                },
                update = { it.setImageURI(uri) },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Gray200)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Purple25)
                    .border(1.dp, Purple300, RoundedCornerShape(9.dp))
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.docs),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    colorFilter = ColorFilter.tint(Purple500)
                )
                Spacer(Modifier.height(5.dp))
                Text("PDF", color = Purple500, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(18.dp)
                .clip(CircleShape)
                .background(Error500)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Text("×", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TaskTextField(
    label: String,
    value: String,
    placeholder: String,
    isError: Boolean,
    singleLine: Boolean,
    imeAction: ImeAction,
    icon: Int?,
    onValueChange: (String) -> Unit
) {
    Text(label, color = Gray600, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (singleLine) 52.dp else 94.dp),
        placeholder = { Text(placeholder, color = Gray400, fontSize = 14.sp) },
        leadingIcon = icon?.let { drawable ->
            {
                androidx.compose.foundation.Image(
                    painter = painterResource(drawable),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    colorFilter = ColorFilter.tint(Purple500)
                )
            }
        },
        singleLine = singleLine,
        isError = isError,
        shape = RoundedCornerShape(9.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple500,
            unfocusedBorderColor = Gray400,
            errorBorderColor = Error500,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Purple500
        ),
        textStyle = androidx.compose.ui.text.TextStyle(color = Gray900, fontSize = 14.sp),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = imeAction)
    )
    if (isError) {
        Spacer(Modifier.height(4.dp))
        Text("Task title is required.", color = Error500, fontSize = 11.sp)
    }
}

@Composable
private fun TaskSelector(
    label: String,
    value: String,
    placeholder: String,
    icon: Int,
    onClick: () -> Unit
) {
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
        androidx.compose.foundation.Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(Purple500)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = value.ifBlank { placeholder },
            color = if (value.isBlank()) Gray600 else Gray900,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp
        )
        Text("⌄", color = Purple500, fontSize = 22.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskSelectionBottomSheet(
    configuration: SelectorSheetConfiguration,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var draftSelection by remember(configuration.title, configuration.selectedValue) {
        mutableStateOf(configuration.selectedValue)
    }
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
                .padding(horizontal = 28.dp, vertical = 34.dp)
                .navigationBarsPadding()
        ) {
            Text(configuration.title, color = Gray900, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(configuration.subtitle, color = Gray500, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                configuration.options.forEach { option ->
                    TaskSelectionOptionRow(
                        text = option.value,
                        selected = draftSelection == option.value,
                        onClick = { draftSelection = option.value }
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Purple500
                    )
                ) {
                    Text("Cancel", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { onConfirm(draftSelection) },
                    enabled = draftSelection.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Purple100,
                        contentColor = Color.White,
                        disabledContentColor = Color.White
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (draftSelection.isBlank()) {
                                    Modifier.background(Purple100, RoundedCornerShape(25.dp))
                                } else {
                                    Modifier.background(
                                        Brush.horizontalGradient(listOf(Purple500, Purple600)),
                                        RoundedCornerShape(25.dp)
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Select", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskSelectionOptionRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, if (selected) Purple500 else Gray400, RoundedCornerShape(9.dp))
            .background(if (selected) Purple25 else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = Gray900,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) Purple500 else Color.White)
                .border(if (selected) 0.dp else 1.dp, if (selected) Purple500 else Gray400, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CreateTaskActionBar(modifier: Modifier = Modifier, onClick: () -> Unit) {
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
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(27.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Purple500, Purple600)), RoundedCornerShape(27.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Create Task", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
