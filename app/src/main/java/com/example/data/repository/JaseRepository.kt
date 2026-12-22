package com.example.data.repository

import com.example.data.dao.ActivityLogDao
import com.example.data.dao.CollaborationDao
import com.example.data.dao.ProjectDao
import com.example.data.dao.TaskDao
import com.example.data.model.ActivityLogEntity
import com.example.data.model.CollaborationMessageEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TeamMember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class JaseRepository(
    private val taskDao: TaskDao,
    private val projectDao: ProjectDao,
    private val collaborationDao: CollaborationDao,
    private val activityLogDao: ActivityLogDao,
    private val externalScope: CoroutineScope
) {
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val allMessages: Flow<List<CollaborationMessageEntity>> = collaborationDao.getAllMessages()
    val recentActivities: Flow<List<ActivityLogEntity>> = activityLogDao.getRecentActivities()

    // Active Team Roster
    val teamMembers: List<TeamMember> = listOf(
        TeamMember(
            id = "m_1",
            name = "Jase Miller",
            role = "Lead Creator & Host",
            status = "Filming Studio A",
            avatarColor = "#8A2BE2",
            isOnline = true,
            activeTasks = 4,
            handle = "@Jase"
        ),
        TeamMember(
            id = "m_2",
            name = "Maya Lin",
            role = "Senior Video Editor",
            status = "Editing 128BPM cut",
            avatarColor = "#FE2C55",
            isOnline = true,
            activeTasks = 3,
            handle = "@Maya"
        ),
        TeamMember(
            id = "m_3",
            name = "Alex Rivera",
            role = "Creative Director",
            status = "Reviewing hooks",
            avatarColor = "#FFB300",
            isOnline = true,
            activeTasks = 2,
            handle = "@Alex"
        ),
        TeamMember(
            id = "m_4",
            name = "Elena Vance",
            role = "Motion Graphics & FX",
            status = "Exporting CapCut captions",
            avatarColor = "#00F2FE",
            isOnline = true,
            activeTasks = 2,
            handle = "@Elena"
        ),
        TeamMember(
            id = "m_5",
            name = "Jordan King",
            role = "Cinematographer & Audio",
            status = "Macro Lens Setup",
            avatarColor = "#00E676",
            isOnline = false,
            activeTasks = 1,
            handle = "@Jordan"
        )
    )

    fun getTasksByProject(projectId: Long): Flow<List<TaskEntity>> {
        return taskDao.getTasksByProject(projectId)
    }

    fun getMessagesByChannel(channel: String): Flow<List<CollaborationMessageEntity>> {
        return collaborationDao.getMessagesByChannel(channel)
    }

    suspend fun insertTask(task: TaskEntity): Long {
        val id = taskDao.insertTask(task)
        activityLogDao.insertActivity(
            ActivityLogEntity(
                projectId = task.projectId,
                userName = "You",
                actionText = "Added new task '${task.title}' to ${task.stage}",
                badgeType = "TASK_CREATE"
            )
        )
        return id
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateTaskStage(taskId: Long, taskTitle: String, newStage: String, projectId: Long) {
        val now = System.currentTimeMillis()
        taskDao.updateStage(taskId, newStage, now)
        activityLogDao.insertActivity(
            ActivityLogEntity(
                projectId = projectId,
                userName = "You",
                actionText = "Moved '$taskTitle' to $newStage",
                badgeType = "STAGE"
            )
        )
    }

    suspend fun toggleTaskComplete(taskId: Long, taskTitle: String, isCompleted: Boolean, projectId: Long) {
        val now = System.currentTimeMillis()
        taskDao.updateCompleted(taskId, isCompleted, now)
        activityLogDao.insertActivity(
            ActivityLogEntity(
                projectId = projectId,
                userName = "You",
                actionText = if (isCompleted) "Completed '$taskTitle' 🎉" else "Reopened '$taskTitle'",
                badgeType = if (isCompleted) "APPROVAL" else "STAGE"
            )
        )
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTaskById(taskId)
    }

    suspend fun insertProject(project: ProjectEntity): Long {
        val id = projectDao.insertProject(project)
        activityLogDao.insertActivity(
            ActivityLogEntity(
                projectId = id,
                userName = "You",
                actionText = "Launched new project '${project.title}'",
                badgeType = "DROP"
            )
        )
        return id
    }

    suspend fun deleteProject(projectId: Long) {
        projectDao.deleteProjectById(projectId)
    }

    suspend fun sendMessage(
        channel: String,
        content: String,
        tagMention: String? = null,
        attachmentType: String? = null,
        attachmentTitle: String? = null
    ) {
        val userMsg = CollaborationMessageEntity(
            projectId = 1,
            channel = channel,
            senderName = "You (Producer)",
            senderRole = "Workspace Admin",
            senderAvatarColor = "#00F2FE",
            content = content,
            tagMention = tagMention,
            attachmentType = attachmentType,
            attachmentTitle = attachmentTitle,
            timestamp = System.currentTimeMillis()
        )
        collaborationDao.insertMessage(userMsg)

        // Trigger realistic team collaboration response after a short delay
        simulateTeammateReply(channel, content)
    }

    private fun simulateTeammateReply(channel: String, userMessage: String) {
        externalScope.launch(Dispatchers.IO) {
            delay(1200) // Brief natural pause
            val reply = when {
                userMessage.contains("hook", ignoreCase = true) -> {
                    Triple(
                        "Alex Rivera",
                        "Creative Director",
                        "Agreed! I'm A/B testing 2 variations of that 3s intro now. Retention curve should jump past 80%."
                    )
                }
                userMessage.contains("edit", ignoreCase = true) || userMessage.contains("cut", ignoreCase = true) -> {
                    Triple(
                        "Maya Lin",
                        "Senior Video Editor",
                        "Got it! Rendered the 4K 60fps cut with the zoom punches. Ready for review."
                    )
                }
                userMessage.contains("drop", ignoreCase = true) || userMessage.contains("time", ignoreCase = true) -> {
                    Triple(
                        "Jase Miller",
                        "Lead Creator",
                        "Countdown is ticking! We're locking the final master 45 minutes before peak 7:00 PM drop."
                    )
                }
                userMessage.contains("caption", ignoreCase = true) || userMessage.contains("font", ignoreCase = true) -> {
                    Triple(
                        "Elena Vance",
                        "Motion Graphics",
                        "Updated the kinetic caption presets to high-contrast cyan with sound pop effects."
                    )
                }
                else -> {
                    val randomTeammates = listOf(
                        Triple("Maya Lin", "Senior Video Editor", "Noted! Checking the project board and updating the timeline."),
                        Triple("Alex Rivera", "Creative Director", "On it! Tracking the viral pacing across the board."),
                        Triple("Jase Miller", "Lead Creator", "Awesome sync. Let's keep the pipeline moving towards the 7 PM drop!")
                    )
                    randomTeammates.random()
                }
            }

            val avatarColor = when (reply.first) {
                "Maya Lin" -> "#FE2C55"
                "Alex Rivera" -> "#FFB300"
                "Elena Vance" -> "#00F2FE"
                else -> "#8A2BE2"
            }

            collaborationDao.insertMessage(
                CollaborationMessageEntity(
                    projectId = 1,
                    channel = channel,
                    senderName = reply.first,
                    senderRole = reply.second,
                    senderAvatarColor = avatarColor,
                    content = reply.third,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
