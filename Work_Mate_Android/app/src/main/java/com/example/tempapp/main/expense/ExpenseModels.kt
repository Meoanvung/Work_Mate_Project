package com.example.tempapp.main.expense

enum class ExpenseFilter(val label: String) {
    Review("Review"),
    Approved("Approved"),
    Rejected("Rejected")
}

enum class ExpenseStatus(val filter: ExpenseFilter) {
    Review(ExpenseFilter.Review),
    Approved(ExpenseFilter.Approved),
    Rejected(ExpenseFilter.Rejected)
}

data class ExpenseRequest(
    val id: String,
    val submittedDateLabel: String,
    val typeLabel: String,
    val totalExpenseLabel: String,
    val status: ExpenseStatus,
    val decisionLabel: String? = null,
    val decidedBy: String? = null,
    val transactionDateLabel: String = "",
    val description: String = "",
    val receiptUri: String? = null
)

data class ExpenseDraft(
    val receiptUri: String,
    val category: String,
    val transactionDateLabel: String,
    val amountLabel: String,
    val description: String
)

val seedExpenseRequests = listOf(
    ExpenseRequest("expense-review-27", "27 September 2024", "E-Learning", "\$55", ExpenseStatus.Review),
    ExpenseRequest("expense-review-24", "24 September 2024", "E-Learning", "\$55", ExpenseStatus.Review),
    ExpenseRequest("expense-review-21", "21 September 2024", "E-Learning", "\$55", ExpenseStatus.Review),
    ExpenseRequest("expense-approved-18", "18 September 2024", "E-Learning", "\$55", ExpenseStatus.Approved, "Approved at 19 Sept 2024", "Elaine"),
    ExpenseRequest("expense-approved-14", "14 September 2024", "E-Learning", "\$55", ExpenseStatus.Approved, "Approved at 19 Sept 2024", "Elaine"),
    ExpenseRequest("expense-rejected-27", "27 September 2024", "Business Trip", "\$100", ExpenseStatus.Rejected, "Rejected at 28 Sept 2024", "Elaine"),
    ExpenseRequest("expense-rejected-24", "24 September 2024", "Business Trip", "\$100", ExpenseStatus.Rejected, "Rejected at 28 Sept 2024", "Elaine")
)
