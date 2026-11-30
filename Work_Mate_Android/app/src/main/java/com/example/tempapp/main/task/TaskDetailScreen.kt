package com.example.tempapp.main.task

import android.net.Uri
import android.widget.ImageView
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.example.tempapp.ui.theme.Gray100
import com.example.tempapp.ui.theme.Gray200
import com.example.tempapp.ui.theme.Gray400
import com.example.tempapp.ui.theme.Gray500
import com.example.tempapp.ui.theme.Gray600
import com.example.tempapp.ui.theme.Gray700
import com.example.tempapp.ui.theme.Gray900
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple300
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Success50
import com.example.tempapp.ui.theme.Success600

@Composable
fun TaskDetailScreen(
    task: TaskItem,
    onBackClick: () -> Unit,
    onAddComment: (TaskComment) -> Unit
) {
    var commentDraft by rememberSaveable(task.title) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Purple25)
    ) {
        TaskDetailTopBar(onBackClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .padding(bottom = 24.dp)
        ) {
            TaskDetailCard(
                task = task,
                commentDraft = commentDraft,
                onCommentDraftChange = { commentDraft = it },
                onSendComment = {
                    val text = commentDraft.trim()
                    if (text.isNotBlank()) {
                        onAddComment(
                            TaskComment(
                                author = "You",
                                role = "Team Member",
                                timestamp = "Just now",
                                message = text
                            )
                        )
                        commentDraft = ""
                    }
                }
            )
        }
    }
}

@Composable
private fun TaskDetailTopBar(onBackClick: () -> Unit) {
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
            text = "Task Details",
            modifier = Modifier.align(Alignment.Center),
            color = Gray900,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TaskDetailCard(
    task: TaskItem,
    commentDraft: String,
    onCommentDraftChange: (String) -> Unit,
    onSendComment: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        TaskIdentityHeader(task)
        Spacer(Modifier.height(12.dp))
        TaskAttachmentGallery(task)
        Spacer(Modifier.height(14.dp))
        TaskDescription(task.description)
        Spacer(Modifier.height(16.dp))
        TaskMetadata(task)
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = Gray200)
        Spacer(Modifier.height(14.dp))
        TaskAssignee(task.assignee)
        Spacer(Modifier.height(16.dp))
        TaskComments(
            comments = task.commentItems,
            visibleCount = task.comments,
            draft = commentDraft,
            onDraftChange = onCommentDraftChange,
            onSend = onSendComment
        )
    }
}

@Composable
private fun TaskIdentityHeader(task: TaskItem) {
    val status = taskStatusStyle(task.stage)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(task.title, color = Gray900, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(task.createdAt, color = Gray500, fontSize = 11.sp)
        }
        Spacer(Modifier.width(10.dp))
        StageChip(status)
    }
}

private data class StageStyle(val label: String, val icon: Int, val background: Color, val color: Color)

private fun taskStatusStyle(stage: TaskStage): StageStyle = when (stage) {
    TaskStage.ToDo -> StageStyle("To Do", R.drawable.todo, Gray100, Gray700)
    TaskStage.InProgress -> StageStyle("In Progress", R.drawable.in_progress, Gray100, Gray700)
    TaskStage.Done -> StageStyle("Done", R.drawable.done, Success50, Success600)
}

@Composable
private fun StageChip(style: StageStyle) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(style.background)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(style.icon),
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            colorFilter = ColorFilter.tint(style.color)
        )
        Spacer(Modifier.width(4.dp))
        Text(style.label, color = style.color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TaskAttachmentGallery(task: TaskItem) {
    if (task.attachmentUris.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Purple25),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.task_doc),
                    contentDescription = null,
                    modifier = Modifier.size(76.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("Task workspace", color = Purple500, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    } else {
        val primary = task.attachmentUris.first()
        AttachmentTile(primary, Modifier.fillMaxWidth().height(176.dp))
        if (task.attachmentUris.size > 1) {
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                task.attachmentUris.drop(1).take(3).forEach { uri ->
                    AttachmentTile(uri, Modifier.weight(1f).height(64.dp))
                }
            }
        }
    }
}

@Composable
private fun AttachmentTile(uriValue: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = Uri.parse(uriValue)
    val isImage = context.contentResolver.getType(uri)?.startsWith("image/") == true ||
        uri.lastPathSegment.orEmpty().substringAfterLast('.', "").lowercase() in setOf("jpg", "jpeg", "png")
    if (isImage) {
        AndroidView(
            factory = { viewContext ->
                ImageView(viewContext).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
            },
            update = { it.setImageURI(uri) },
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Gray100)
        )
    } else {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Purple300, RoundedCornerShape(8.dp))
                .background(Purple25),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.docs),
                contentDescription = "PDF attachment",
                modifier = Modifier.size(30.dp),
                colorFilter = ColorFilter.tint(Purple500)
            )
            Text("PDF", color = Purple500, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TaskDescription(description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Gray200, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text("Description", color = Gray900, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(
            text = description.ifBlank { "No description provided." },
            color = Gray600,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun TaskMetadata(task: TaskItem) {
    Row(modifier = Modifier.fillMaxWidth()) {
        TaskMetadataItem(
            label = "Priority",
            value = task.priority.ifBlank { "Not set" },
            icon = R.drawable.flag,
            accent = Error500,
            modifier = Modifier.weight(1f)
        )
        TaskMetadataItem(
            label = "Difficulty",
            value = task.difficulty.ifBlank { "Not set" },
            icon = R.drawable.status,
            accent = Purple500,
            modifier = Modifier.weight(1.35f)
        )
    }
    Spacer(Modifier.height(14.dp))
    TaskMetadataItem(
        label = "Due Date",
        value = task.deadline.ifBlank { "No due date" },
        icon = R.drawable.calendar,
        accent = Purple500,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun TaskMetadataItem(label: String, value: String, icon: Int, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(end = 8.dp)) {
        Text(label, color = Gray600, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (accent == Error500) Error500 else Purple100),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(value, color = Gray900, fontSize = 11.sp, maxLines = 2)
        }
    }
}

@Composable
private fun TaskAssignee(assignee: String) {
    val shownAssignee = assignee.ifBlank { "Not assigned" }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Purple100),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.person),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(Purple500)
            )
        }
        Spacer(Modifier.width(9.dp))
        Column {
            Text("Assignee", color = Gray900, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(shownAssignee, color = if (assignee.isBlank()) Gray500 else Purple500, fontSize = 13.sp)
        }
    }
}

@Composable
private fun TaskComments(
    comments: List<TaskComment>,
    visibleCount: Int,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Comment Section", color = Gray900, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(6.dp))
        Image(
            painter = painterResource(R.drawable.message),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            colorFilter = ColorFilter.tint(Gray500)
        )
        Spacer(Modifier.width(3.dp))
        Text(visibleCount.toString(), color = Gray500, fontSize = 12.sp)
    }
    if (comments.isEmpty()) {
        Spacer(Modifier.height(9.dp))
        Text("No comments yet. Start the conversation below.", color = Gray500, fontSize = 12.sp)
    } else {
        comments.forEach { comment ->
            Spacer(Modifier.height(12.dp))
            CommentRow(comment)
        }
    }
    Spacer(Modifier.height(14.dp))
    CommentComposer(draft, onDraftChange, onSend)
}

@Composable
private fun CommentRow(comment: TaskComment) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Purple100),
            contentAlignment = Alignment.Center
        ) {
            Text(comment.author.take(1), color = Purple500, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(comment.author, color = Gray900, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(comment.role, color = Purple500, fontSize = 11.sp)
                }
                Text(comment.timestamp, color = Gray500, fontSize = 10.sp)
            }
            Spacer(Modifier.height(5.dp))
            Text(comment.message, color = Gray600, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun CommentComposer(draft: String, onDraftChange: (String) -> Unit, onSend: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Gray200, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = Gray900, fontSize = 12.sp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSend = { onSend() }),
                decorationBox = { innerTextField ->
                    if (draft.isBlank()) Text("Write a comment...", color = Gray400, fontSize = 12.sp)
                    innerTextField()
                }
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (draft.isBlank()) Gray400 else Purple500)
                .clickable(enabled = draft.isNotBlank(), onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Text("➤", color = Color.White, fontSize = 18.sp)
        }
    }
}
