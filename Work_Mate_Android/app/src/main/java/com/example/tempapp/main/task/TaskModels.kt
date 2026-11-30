package com.example.tempapp.main.task

enum class TaskStage {
    ToDo,
    InProgress,
    Done
}

enum class TaskFilter(val label: String) {
    ToDo("To Do"),
    InProgress("In Progress"),
    Finish("Finish")
}

data class TaskComment(
    val author: String,
    val role: String,
    val timestamp: String,
    val message: String
)

data class TaskItem(
    val title: String,
    val stage: TaskStage,
    val priority: String,
    val deadline: String,
    val comments: Int,
    val participantLabels: List<String>,
    val description: String = "",
    val assignee: String = "",
    val difficulty: String = "",
    val attachmentUris: List<String> = emptyList(),
    val createdAt: String = "Created 27 Sept 2024",
    val commentItems: List<TaskComment> = emptyList()
)

data class CreateTaskDraft(
    val title: String,
    val description: String,
    val assignee: String,
    val priority: String,
    val difficulty: String,
    val attachmentUris: List<String>
)

private val designComments = listOf(
    TaskComment(
        author = "Jason",
        role = "Product Manager",
        timestamp = "28 Sept 2024 5:53 AM",
        message = "Dude, how long it will take? any blocker? need the update asap"
    ),
    TaskComment(
        author = "Alice",
        role = "Sr Front End Developer",
        timestamp = "29 Sept 2024 5:53 AM",
        message = "Main still testing, will be push at 04:00 PM"
    )
)

val seedTaskItems = listOf(
    TaskItem(
        title = "Wiring Dashboard Analytics",
        stage = TaskStage.InProgress,
        priority = "High",
        deadline = "27 Sept",
        comments = 2,
        participantLabels = listOf("JD", "AM", "LS"),
        description = "Wire the dashboard analytics experience and validate the reporting states.",
        assignee = "Alice - Sr Front End Developer",
        difficulty = "Intermediate (5 Days)",
        commentItems = designComments
    ),
    TaskItem(
        title = "API Dashboard Analytics Integration",
        stage = TaskStage.InProgress,
        priority = "High",
        deadline = "27 Sept",
        comments = 2,
        participantLabels = listOf("JD", "AM", "LS"),
        description = "Connect dashboard UI components with the analytics API and test the data states.",
        assignee = "Alice - Sr Front End Developer",
        difficulty = "Advanced (1 Week)",
        commentItems = designComments
    ),
    TaskItem(
        title = "Slicing Dashboard Analytics",
        stage = TaskStage.Done,
        priority = "High",
        deadline = "27 Sept",
        comments = 2,
        participantLabels = listOf("JD", "AM", "LS"),
        description = "Slice and polish the dashboard analytics screens for handoff.",
        assignee = "Ivankov - Sr Front End Developer",
        difficulty = "Moderate (3 Days)",
        commentItems = designComments
    ),
    TaskItem(
        title = "Mobile App Design System",
        stage = TaskStage.ToDo,
        priority = "Medium",
        deadline = "28 Sept",
        comments = 5,
        participantLabels = listOf("AR", "MH"),
        description = "Organize and document reusable mobile design-system components.",
        assignee = "Brahm - Mid Front End Developer",
        difficulty = "Moderate (3 Days)",
        commentItems = designComments
    )
)
