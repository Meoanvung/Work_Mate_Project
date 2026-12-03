package com.example.tempapp.main.expense

import android.app.DatePickerDialog
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.ImageView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.tempapp.ui.theme.Purple100
import com.example.tempapp.ui.theme.Purple25
import com.example.tempapp.ui.theme.Purple300
import com.example.tempapp.ui.theme.Purple500
import com.example.tempapp.ui.theme.Purple600
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val MAX_RECEIPT_BYTES = 5 * 1024 * 1024L

private val expenseCategories = listOf(
    "Business Trip",
    "Office Supplies",
    "Meals and Entertainment",
    "Professional Development",
    "Home Office Expenses",
    "Mileage Reimbursement",
    "Miscellaneous Expenses"
)

private val receiptMimeTypes = arrayOf(
    "application/pdf",
    "image/jpeg",
    "image/png"
)

private sealed interface ReceiptValidation {
    data object Valid : ReceiptValidation
    data object Unsupported : ReceiptValidation
    data object TooLarge : ReceiptValidation
    data object Unavailable : ReceiptValidation
}

@Composable
fun ExpenseSubmissionScreen(
    onBackClick: () -> Unit,
    onSubmitDraft: (ExpenseDraft) -> Unit
) {
    val context = LocalContext.current
    var receiptUri by rememberSaveable { mutableStateOf<String?>(null) }
    var receiptError by rememberSaveable { mutableStateOf<String?>(null) }
    var category by rememberSaveable { mutableStateOf("") }
    var transactionDateMillis by rememberSaveable { mutableStateOf(0L) }
    var amount by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var showCategorySheet by rememberSaveable { mutableStateOf(false) }
    var showRequiredHint by rememberSaveable { mutableStateOf(false) }

    val transactionDate = transactionDateMillis.takeIf { it > 0L }?.let(::formatExpenseDate).orEmpty()
    val isAmountValid = amount.toExpenseAmount() != null
    val canSubmit = receiptUri != null && category.isNotBlank() && transactionDate.isNotBlank() && isAmountValid

    val receiptPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        when (validateReceipt(context.contentResolver, uri)) {
            ReceiptValidation.Valid -> {
                try {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) {
                    // Some document providers grant temporary read access only.
                }
                receiptUri = uri.toString()
                receiptError = null
            }

            ReceiptValidation.Unsupported -> receiptError = "Only PDF, JPEG, or PNG files are allowed."
            ReceiptValidation.TooLarge -> receiptError = "The receipt must be 5 MB or smaller."
            ReceiptValidation.Unavailable -> receiptError = "This file could not be read. Please choose another file."
        }
    }

    fun openDatePicker() {
        val calendar = Calendar.getInstance().apply {
            if (transactionDateMillis > 0L) timeInMillis = transactionDateMillis
        }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                transactionDateMillis = Calendar.getInstance().apply {
                    set(year, month, day, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Box(modifier = Modifier.fillMaxSize().background(Purple25)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showCategorySheet) Modifier.blur(7.dp) else Modifier)
        ) {
            ExpenseSubmissionTopBar(onBackClick)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .padding(bottom = 96.dp)
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.expense_header),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(14.dp)
                ) {
                    Text("Fill Claim Information", color = Gray900, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Information about claim details", color = Gray500, fontSize = 12.sp)
                    Spacer(Modifier.height(15.dp))
                    ReceiptPickerField(
                        receiptUri = receiptUri,
                        error = receiptError,
                        onPick = { receiptPicker.launch(receiptMimeTypes) },
                        onRemove = {
                            receiptUri = null
                            receiptError = null
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                    ExpenseSelectorField(
                        label = "Expense Category",
                        value = category,
                        placeholder = "Select Category",
                        icon = R.drawable.status,
                        onClick = { showCategorySheet = true }
                    )
                    Spacer(Modifier.height(15.dp))
                    ExpenseSelectorField(
                        label = "Transaction Date",
                        value = transactionDate,
                        placeholder = "Enter Transaction Date",
                        icon = R.drawable.calendar,
                        onClick = ::openDatePicker
                    )
                    Spacer(Modifier.height(15.dp))
                    ExpenseAmountField(
                        value = amount,
                        onValueChange = {
                            amount = it
                            if (it.toExpenseAmount() != null) showRequiredHint = false
                        }
                    )
                    Spacer(Modifier.height(15.dp))
                    ExpenseDescriptionField(
                        value = description,
                        onValueChange = { description = it }
                    )
                    if (showRequiredHint && !canSubmit) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Please add a receipt, category, transaction date, and valid amount.",
                            color = Error500,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        ExpenseSubmitActionBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            enabled = canSubmit,
            onClick = {
                if (!canSubmit) {
                    showRequiredHint = true
                } else {
                    onSubmitDraft(
                        ExpenseDraft(
                            receiptUri = receiptUri.orEmpty(),
                            category = category,
                            transactionDateLabel = transactionDate,
                            amountLabel = amount.toExpenseAmount().formatExpenseAmount(),
                            description = description.trim()
                        )
                    )
                }
            }
        )

        if (showCategorySheet) {
            ExpenseCategorySheet(
                selectedValue = category,
                onDismiss = { showCategorySheet = false },
                onConfirm = {
                    category = it
                    showCategorySheet = false
                }
            )
        }
    }
}

@Composable
private fun ExpenseSubmissionTopBar(onBackClick: () -> Unit) {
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
                .size(32.dp)
                .clip(CircleShape)
                .background(Purple25)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = Purple500, fontSize = 29.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text(
            "Submit Expense",
            modifier = Modifier.align(Alignment.Center),
            color = Gray900,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ReceiptPickerField(
    receiptUri: String?,
    error: String?,
    onPick: () -> Unit,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (receiptUri == null) 108.dp else 222.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Purple300, RoundedCornerShape(8.dp))
            .background(Purple25)
            .clickable(enabled = receiptUri == null, onClick = onPick),
        contentAlignment = Alignment.Center
    ) {
        if (receiptUri == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Purple100),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(R.drawable.upload),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        colorFilter = ColorFilter.tint(Purple500)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Upload Claim Document", color = Purple500, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(3.dp))
                Text("Format should be in .pdf .jpeg .png less than 5MB", color = Gray500, fontSize = 10.sp)
            }
        } else {
            ReceiptPreview(uriValue = receiptUri)
        }
        if (receiptUri != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF04438))
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    error?.let {
        Spacer(Modifier.height(7.dp))
        Text(it, color = Error500, fontSize = 11.sp)
    }
}

@Composable
private fun ReceiptPreview(uriValue: String) {
    val context = LocalContext.current
    val uri = remember(uriValue) { Uri.parse(uriValue) }
    val isImage = context.contentResolver.getType(uri)?.startsWith("image/") == true ||
        receiptExtension(uri, context.contentResolver) in setOf("jpg", "jpeg", "png")
    if (isImage) {
        AndroidView(
            factory = { viewContext ->
                ImageView(viewContext).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageURI(uri)
                }
            },
            update = { it.setImageURI(uri) },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.docs),
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                colorFilter = ColorFilter.tint(Purple500)
            )
            Spacer(Modifier.height(8.dp))
            Text("PDF Receipt", color = Purple500, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ExpenseSelectorField(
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
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Gray400, RoundedCornerShape(8.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(17.dp),
            colorFilter = ColorFilter.tint(Purple500)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            value.ifBlank { placeholder },
            modifier = Modifier.weight(1f),
            color = if (value.isBlank()) Gray400 else Gray900,
            fontSize = 13.sp
        )
        Text("⌄", color = Purple500, fontSize = 21.sp)
    }
}

@Composable
private fun ExpenseAmountField(value: String, onValueChange: (String) -> Unit) {
    Text("Expense Amount (\$USD)", color = Gray600, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        placeholder = { Text("Enter Amount", color = Gray400, fontSize = 13.sp) },
        leadingIcon = {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.expense),
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                colorFilter = ColorFilter.tint(Purple500)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple500,
            unfocusedBorderColor = Gray400,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Purple500
        ),
        textStyle = androidx.compose.ui.text.TextStyle(color = Gray900, fontSize = 13.sp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
    )
}

@Composable
private fun ExpenseDescriptionField(value: String, onValueChange: (String) -> Unit) {
    Text("Expense Description", color = Gray600, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().height(90.dp),
        placeholder = { Text("Enter Expense Description", color = Gray400, fontSize = 13.sp) },
        singleLine = false,
        maxLines = 4,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple500,
            unfocusedBorderColor = Gray400,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Purple500
        ),
        textStyle = androidx.compose.ui.text.TextStyle(color = Gray900, fontSize = 13.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
    )
}

@Composable
private fun ExpenseSubmitActionBar(modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 11.dp)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = shape,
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
                    .background(
                        if (enabled) Brush.horizontalGradient(listOf(Purple500, Purple600))
                        else Brush.horizontalGradient(listOf(Purple100, Purple100)),
                        shape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Submit Expense", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseCategorySheet(
    selectedValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var draftSelection by remember(selectedValue) { mutableStateOf(selectedValue) }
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
                .padding(horizontal = 18.dp, vertical = 28.dp)
                .navigationBarsPadding()
        ) {
            Text("Expense Category", color = Gray900, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("Select Expense Category", color = Gray500, fontSize = 12.sp)
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                expenseCategories.forEach { option ->
                    ExpenseCategoryOption(
                        text = option,
                        selected = draftSelection == option,
                        onClick = { draftSelection = option }
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Purple500),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple500)
                ) { Text("Close Message", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = { onConfirm(draftSelection) },
                    enabled = draftSelection.isNotBlank(),
                    modifier = Modifier.weight(1f).height(48.dp),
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
                            .background(
                                if (draftSelection.isNotBlank()) Brush.horizontalGradient(listOf(Purple500, Purple600))
                                else Brush.horizontalGradient(listOf(Purple100, Purple100)),
                                RoundedCornerShape(25.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) { Text("Submit Date", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
private fun ExpenseCategoryOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) Purple500 else Gray400, RoundedCornerShape(8.dp))
            .background(if (selected) Purple25 else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, modifier = Modifier.weight(1f), color = Gray900, fontSize = 12.sp)
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(CircleShape)
                .background(if (selected) Purple500 else Color.White)
                .border(if (selected) 0.dp else 1.dp, if (selected) Purple500 else Gray400, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun validateReceipt(resolver: android.content.ContentResolver, uri: Uri): ReceiptValidation {
    val mimeType = resolver.getType(uri)?.lowercase()
    val extension = receiptExtension(uri, resolver)
    if (mimeType !in receiptMimeTypes && extension !in setOf("pdf", "jpg", "jpeg", "png")) {
        return ReceiptValidation.Unsupported
    }
    val size = resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor: Cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (cursor.moveToFirst() && column >= 0 && !cursor.isNull(column)) cursor.getLong(column) else null
    } ?: receiptBoundedSize(resolver, uri) ?: return ReceiptValidation.Unavailable
    return if (size > MAX_RECEIPT_BYTES) ReceiptValidation.TooLarge else ReceiptValidation.Valid
}

private fun receiptExtension(uri: Uri, resolver: android.content.ContentResolver): String {
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && column >= 0) cursor.getString(column) else null
    } ?: uri.lastPathSegment?.substringAfterLast('/') ?: ""
    return name.substringAfterLast('.', "").lowercase()
}

private fun receiptBoundedSize(resolver: android.content.ContentResolver, uri: Uri): Long? = runCatching {
    resolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > MAX_RECEIPT_BYTES) return@use total
        }
        total
    }
}.getOrNull()

private fun String.toExpenseAmount(): Double? = replace(",", "").trim().toDoubleOrNull()?.takeIf { it > 0.0 }

private fun Double?.formatExpenseAmount(): String {
    val amount = this ?: 0.0
    return if (amount % 1.0 == 0.0) "\$${amount.toInt()}" else "\$${"%.2f".format(Locale.US, amount)}"
}

private fun formatExpenseDate(millis: Long): String =
    SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(millis)
