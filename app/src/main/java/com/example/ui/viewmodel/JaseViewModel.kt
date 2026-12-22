package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActivityLogEntity
import com.example.data.model.CollaborationMessageEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStage
import com.example.data.model.TeamMember
import com.example.data.repository.JaseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppTab(val label: String) {
    DASHBOARD("Dashboard"),
    BOARD("Pipeline"),
    COLLAB("Collab Hub"),
    TRACKER("Tracker")
}

data class DashboardStats(
    val totalTasks: Int = 0,
    val activeTasks: Int = 0,
    val reviewTasks: Int = 0,
    val completedTasks: Int = 0,
    val totalTargetViews: Long = 0L,
    val currentViews: Long = 0L,
    val readinessPercentage: Int = 0
)

class JaseViewModel(
    private val repository: JaseRepository
) : ViewModel() {

    // Current Tab
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    // Filters
    private val _selectedProjectId = MutableStateFlow<Long?>(null)
    val selectedProjectId: StateFlow<Long?> = _selectedProjectId.asStateFlow()

    private val _selectedStageFilter = MutableStateFlow<TaskStage?>(null)
    val selectedStageFilter: StateFlow<TaskStage?> = _selectedStageFilter.asStateFlow()

    private val _selectedPriorityFilter = MutableStateFlow<TaskPriority?>(null)
    val selectedPriorityFilter: StateFlow<TaskPriority?> = _selectedPriorityFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Collab channel
    private val _activeChannel = MutableStateFlow("general")
    val activeChannel: StateFlow<String> = _activeChannel.asStateFlow()

    // Dialog & UI interaction states
    private val _showCreateTaskDialog = MutableStateFlow(false)
    val showCreateTaskDialog: StateFlow<Boolean> = _showCreateTaskDialog.asStateFlow()

    private val _showCreateProjectDialog = MutableStateFlow(false)
    val showCreateProjectDialog: StateFlow<Boolean> = _showCreateProjectDialog.asStateFlow()

    private val _selectedTaskForDetail = MutableStateFlow<TaskEntity?>(null)
    val selectedTaskForDetail: StateFlow<TaskEntity?> = _selectedTaskForDetail.asStateFlow()

    private val _selectedTeamMember = MutableStateFlow<TeamMember?>(null)
    val selectedTeamMember: StateFlow<TeamMember?> = _selectedTeamMember.asStateFlow()

    // Live Drop Countdown string (e.g. "03h : 28m : 45s")
    private val _countdownText = MutableStateFlow("03h : 42m : 18s")
    val countdownText: StateFlow<String> = _countdownText.asStateFlow()

    // Data streams from repository
    val allProjects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teamMembers: List<TeamMember> = repository.teamMembers

    val recentActivities: StateFlow<List<ActivityLogEntity>> = repository.recentActivities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeChannelMessages: StateFlow<List<CollaborationMessageEntity>> = combine(
        repository.allMessages,
        _activeChannel
    ) { messages, channel ->
        messages.filter { it.channel.equals(channel, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Tasks for Board and Search
    val filteredTasks: StateFlow<List<TaskEntity>> = combine(
        allTasks,
        _selectedProjectId,
        _selectedStageFilter,
        _selectedPriorityFilter,
        _searchQuery
    ) { tasks, projId, stage, priority, query ->
        tasks.filter { task ->
            val matchProject = projId == null || task.projectId == projId
            val matchStage = stage == null || task.stage.equals(stage.name, ignoreCase = true)
            val matchPriority = priority == null || task.priority.equals(priority.name, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true) ||
                    task.tags.contains(query, ignoreCase = true) ||
                    task.assignedMemberName.contains(query, ignoreCase = true)
            matchProject && matchStage && matchPriority && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Computed Dashboard Stats
    val dashboardStats: StateFlow<DashboardStats> = combine(
        allTasks,
        allProjects
    ) { tasks, projects ->
        val total = tasks.size
        val completed = tasks.count { it.isCompleted || it.stage == "PUBLISHED" }
        val active = tasks.count { !it.isCompleted && it.stage != "PUBLISHED" }
        val review = tasks.count { it.stage == "REVIEW" }
        val targetViews = projects.sumOf { it.targetViews }
        val currentViews = projects.sumOf { it.currentViews }
        val readiness = if (total > 0) ((completed.toDouble() / total) * 100).toInt() else 0
        DashboardStats(
            totalTasks = total,
            activeTasks = active,
            reviewTasks = review,
            completedTasks = completed,
            totalTargetViews = targetViews,
            currentViews = currentViews,
            readinessPercentage = readiness
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    init {
        startLiveCountdownTicker()
    }

    private fun startLiveCountdownTicker() {
        viewModelScope.launch {
            var secondsLeft = 3 * 3600 + 42 * 60 + 18
            while (true) {
                delay(1000)
                if (secondsLeft > 0) secondsLeft-- else secondsLeft = 4 * 3600
                val h = secondsLeft / 3600
                val m = (secondsLeft % 3600) / 60
                val s = secondsLeft % 60
                _countdownText.value = String.format(Locale.US, "%02dh : %02dm : %02ds", h, m, s)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setProjectFilter(projectId: Long?) {
        _selectedProjectId.value = projectId
    }

    fun setStageFilter(stage: TaskStage?) {
        _selectedStageFilter.value = stage
    }

    fun setPriorityFilter(priority: TaskPriority?) {
        _selectedPriorityFilter.value = priority
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveChannel(channel: String) {
        _activeChannel.value = channel
    }

    fun openCreateTaskDialog() {
        _showCreateTaskDialog.value = true
    }

    fun closeCreateTaskDialog() {
        _showCreateTaskDialog.value = false
    }

    fun openCreateProjectDialog() {
        _showCreateProjectDialog.value = true
    }

    fun closeCreateProjectDialog() {
        _showCreateProjectDialog.value = false
    }

    fun selectTaskForDetail(task: TaskEntity?) {
        _selectedTaskForDetail.value = task
    }

    fun selectTeamMember(member: TeamMember?) {
        _selectedTeamMember.value = member
    }

    fun advanceTaskStage(task: TaskEntity) {
        viewModelScope.launch {
            val current = TaskStage.entries.find { it.name.equals(task.stage, ignoreCase = true) } ?: TaskStage.IDEATION
            val next = current.next()
            if (next != null) {
                repository.updateTaskStage(task.id, task.title, next.name, task.projectId)
                if (next == TaskStage.PUBLISHED) {
                    repository.toggleTaskComplete(task.id, task.title, true, task.projectId)
                }
            }
        }
    }

    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch {
            val newStatus = !task.isCompleted
            repository.toggleTaskComplete(task.id, task.title, newStatus, task.projectId)
            if (newStatus && task.stage != TaskStage.PUBLISHED.name) {
                repository.updateTaskStage(task.id, task.title, TaskStage.PUBLISHED.name, task.projectId)
            }
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            _selectedTaskForDetail.value = null
        }
    }

    fun createTask(
        title: String,
        description: String,
        projectId: Long,
        stage: TaskStage,
        priority: TaskPriority,
        assigneeName: String,
        tags: String,
        estimatedMinutes: Int
    ) {
        viewModelScope.launch {
            val member = teamMembers.find { it.name == assigneeName } ?: teamMembers.first()
            val newTask = TaskEntity(
                projectId = projectId,
                title = title.trim(),
                description = description.trim(),
                stage = stage.name,
                priority = priority.name,
                assignedMemberName = member.name,
                assignedMemberRole = member.role,
                assignedMemberAvatarColor = member.avatarColor,
                tags = if (tags.startsWith("#")) tags else "#$tags",
                dueDate = System.currentTimeMillis() + (4 * 3600 * 1000L),
                estimatedMinutes = estimatedMinutes,
                isCompleted = false,
                subtasksCount = 3,
                completedSubtasksCount = 0,
                checklistJson = "Draft concepts:false,Execute creative pass:false,Final team review:false"
            )
            repository.insertTask(newTask)
            _showCreateTaskDialog.value = false
        }
    }

    fun createProject(
        title: String,
        description: String,
        category: String,
        targetViews: Long,
        colorHex: String
    ) {
        viewModelScope.launch {
            val project = ProjectEntity(
                title = title.trim(),
                description = description.trim(),
                category = category,
                status = "ACTIVE",
                targetViews = targetViews,
                currentViews = 0,
                targetDropDate = System.currentTimeMillis() + (24 * 3600 * 1000L),
                colorHex = colorHex
            )
            repository.insertProject(project)
            _showCreateProjectDialog.value = false
        }
    }

    fun sendChatMessage(content: String, tagMention: String? = null, attachmentType: String? = null, attachmentTitle: String? = null) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(
                channel = _activeChannel.value,
                content = content.trim(),
                tagMention = tagMention,
                attachmentType = attachmentType,
                attachmentTitle = attachmentTitle
            )
        }
    }

    fun toggleChecklistItem(task: TaskEntity, itemIndex: Int) {
        viewModelScope.launch {
            val items = task.checklistJson.split(",").toMutableList()
            if (itemIndex in items.indices) {
                val parts = items[itemIndex].split(":")
                if (parts.size == 2) {
                    val label = parts[0]
                    val isDone = parts[1].toBoolean()
                    items[itemIndex] = "$label:${!isDone}"
                }
            }
            val newChecklistJson = items.joinToString(",")
            val completedCount = items.count { it.endsWith(":true") }
            val updated = task.copy(
                checklistJson = newChecklistJson,
                completedSubtasksCount = completedCount,
                isCompleted = completedCount == items.size
            )
            repository.updateTask(updated)
            _selectedTaskForDetail.value = updated
        }
    }
}
