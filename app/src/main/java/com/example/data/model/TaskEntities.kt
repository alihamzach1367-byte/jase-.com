package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // e.g. "Viral Sound Sprint", "Sponsor Deal", "Daily Vlogs", "Series"
    val status: String,   // "ACTIVE", "IN_REVIEW", "COMPLETED", "RUSH"
    val targetViews: Long,
    val currentViews: Long = 0,
    val targetDropDate: Long, // timestamp
    val colorHex: String = "#00F2FE",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long,
    val title: String,
    val description: String,
    val stage: String, // "IDEATION", "FILMING", "EDITING", "REVIEW", "PUBLISHED"
    val priority: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val assignedMemberName: String,
    val assignedMemberRole: String,
    val assignedMemberAvatarColor: String,
    val tags: String, // comma separated tags e.g. "#Hook, #TrendingAudio, #CapCut"
    val dueDate: Long,
    val estimatedMinutes: Int = 45,
    val isCompleted: Boolean = false,
    val subtasksCount: Int = 3,
    val completedSubtasksCount: Int = 1,
    val checklistJson: String = "Script Draft:true,Hook Retake:false,Sound Balance:false",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collaboration_messages")
data class CollaborationMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long = 0,
    val channel: String = "general", // "general", "reviews", "brainstorm", "approvals"
    val senderName: String,
    val senderRole: String,
    val senderAvatarColor: String,
    val content: String,
    val tagMention: String? = null,
    val attachmentType: String? = null, // "VIDEO_CUT", "AUDIO_SYNC", "HOOK_TEST", "METRICS"
    val attachmentTitle: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long,
    val userName: String,
    val actionText: String,
    val badgeType: String, // "STAGE", "APPROVAL", "DROP", "TASK_CREATE"
    val timestamp: Long = System.currentTimeMillis()
)

data class TeamMember(
    val id: String,
    val name: String,
    val role: String,
    val status: String,
    val avatarColor: String,
    val isOnline: Boolean = true,
    val activeTasks: Int = 3,
    val handle: String = "@"
)

enum class TaskStage(val displayName: String, val order: Int) {
    IDEATION("Ideation", 0),
    FILMING("Filming", 1),
    EDITING("Editing", 2),
    REVIEW("Review", 3),
    PUBLISHED("Published", 4);

    fun next(): TaskStage? {
        return when (this) {
            IDEATION -> FILMING
            FILMING -> EDITING
            EDITING -> REVIEW
            REVIEW -> PUBLISHED
            PUBLISHED -> null
        }
    }
}

enum class TaskPriority(val displayName: String, val colorHex: String) {
    CRITICAL("Critical", "#FE2C55"),
    HIGH("High", "#FF9100"),
    MEDIUM("Medium", "#00F2FE"),
    LOW("Low", "#94A3B8")
}
