package com.example.tempapp.main.leave

enum class LeaveStatus(val filter: LeaveFilter) {
    Review(LeaveFilter.Review),
    Approved(LeaveFilter.Approved),
    Rejected(LeaveFilter.Rejected)
}

data class LeaveRequest(
    val id: String,
    val submittedDateLabel: String,
    val leavePeriodLabel: String,
    val durationLabel: String,
    val status: LeaveStatus,
    val decisionDateLabel: String,
    val decidedBy: String
)

val seedLeaveRequests = listOf(
    LeaveRequest(
        id = "leave-approved-01",
        submittedDateLabel = "18 September 2024",
        leavePeriodLabel = "20 Sept - 22 Sept",
        durationLabel = "2 Days",
        status = LeaveStatus.Approved,
        decisionDateLabel = "Approved at 19 Sept 2024",
        decidedBy = "Elaine"
    ),
    LeaveRequest(
        id = "leave-rejected-01",
        submittedDateLabel = "21 September 2024",
        leavePeriodLabel = "10 Nov - 17 Nov",
        durationLabel = "7 Days",
        status = LeaveStatus.Rejected,
        decisionDateLabel = "Rejected at 22 Sept 2024",
        decidedBy = "Elaine"
    )
)
