package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.AppDatabase
import com.example.data.repository.JaseRepository
import com.example.ui.components.CreateProjectDialog
import com.example.ui.components.CreateTaskDialog
import com.example.ui.components.InstallGoogleDialog
import com.example.ui.components.LiveDropBadge
import com.example.ui.components.TaskDetailDialog
import com.example.ui.components.TeamMemberDialog
import com.example.ui.screens.BoardScreen
import com.example.ui.screens.CollaborationScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonMint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokMagenta
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.JaseViewModel
import com.example.ui.viewmodel.JaseViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: JaseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val coroutineScope = lifecycleScope
        val database = AppDatabase.getDatabase(this, coroutineScope)
        val repository = JaseRepository(
            taskDao = database.taskDao(),
            projectDao = database.projectDao(),
            collaborationDao = database.collaborationDao(),
            activityLogDao = database.activityLogDao(),
            externalScope = coroutineScope
        )

        val factory = JaseViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[JaseViewModel::class.java]

        setContent {
            MyApplicationTheme {
                JaseApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JaseApp(viewModel: JaseViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val countdownText by viewModel.countdownText.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val filteredTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val selectedProjectId by viewModel.selectedProjectId.collectAsStateWithLifecycle()
    val selectedStage by viewModel.selectedStageFilter.collectAsStateWithLifecycle()
    val selectedPriority by viewModel.selectedPriorityFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()
    val channelMessages by viewModel.activeChannelMessages.collectAsStateWithLifecycle()
    val recentActivities by viewModel.recentActivities.collectAsStateWithLifecycle()

    val showCreateTask by viewModel.showCreateTaskDialog.collectAsStateWithLifecycle()
    val showCreateProject by viewModel.showCreateProjectDialog.collectAsStateWithLifecycle()
    val selectedTaskForDetail by viewModel.selectedTaskForDetail.collectAsStateWithLifecycle()
    val selectedTeamMember by viewModel.selectedTeamMember.collectAsStateWithLifecycle()

    var showProjectMenu by remember { mutableStateOf(false) }
    var showInstallGoogleDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Jase TikTok Brand Mark
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceCardElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, TikTokCyan.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "J",
                                    color = TikTokCyan,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "JASE",
                                    color = TextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = TikTokMagenta.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "TIKTOK",
                                        color = TikTokMagenta,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }

                            val activeProject = allProjects.find { it.id == selectedProjectId }
                            Text(
                                text = activeProject?.title ?: "All Production Sprints",
                                color = TextMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { showProjectMenu = true }
                            )
                        }

                        DropdownMenu(
                            expanded = showProjectMenu,
                            onDismissRequest = { showProjectMenu = false },
                            modifier = Modifier.background(SurfaceCard)
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Sprints & Projects", color = TextPrimary) },
                                onClick = {
                                    viewModel.setProjectFilter(null)
                                    showProjectMenu = false
                                }
                            )
                            allProjects.forEach { proj ->
                                DropdownMenuItem(
                                    text = { Text(proj.title, color = TextPrimary) },
                                    onClick = {
                                        viewModel.setProjectFilter(proj.id)
                                        showProjectMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showInstallGoogleDialog = true },
                        modifier = Modifier.testTag("topbar_install_google")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceCardElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.5f)),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Android,
                                    contentDescription = "Install on Google Device",
                                    tint = NeonMint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { viewModel.openCreateTaskDialog() },
                        modifier = Modifier.testTag("topbar_add_task")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TikTokCyan,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "New Task",
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = TextPrimary
                ),
                windowInsets = WindowInsets.statusBars
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                contentColor = TikTokCyan,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(1.dp, SurfaceBorder)
                    .testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.DASHBOARD,
                    onClick = { viewModel.selectTab(AppTab.DASHBOARD) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.DASHBOARD) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Studio", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TikTokCyan,
                        selectedTextColor = TikTokCyan,
                        indicatorColor = TikTokCyan.copy(alpha = 0.15f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_dashboard")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.BOARD,
                    onClick = { viewModel.selectTab(AppTab.BOARD) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.BOARD) Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary,
                            contentDescription = "Pipeline"
                        )
                    },
                    label = { Text("Pipeline", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TikTokMagenta,
                        selectedTextColor = TikTokMagenta,
                        indicatorColor = TikTokMagenta.copy(alpha = 0.15f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_pipeline")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.COLLAB,
                    onClick = { viewModel.selectTab(AppTab.COLLAB) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.COLLAB) Icons.Filled.Forum else Icons.Outlined.Forum,
                            contentDescription = "Collab Hub"
                        )
                    },
                    label = { Text("Collab", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TikTokCyan,
                        selectedTextColor = TikTokCyan,
                        indicatorColor = TikTokCyan.copy(alpha = 0.15f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_collab")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.TRACKER,
                    onClick = { viewModel.selectTab(AppTab.TRACKER) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.TRACKER) Icons.Filled.Analytics else Icons.Outlined.Analytics,
                            contentDescription = "Tracker"
                        )
                    },
                    label = { Text("Tracker", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonMint,
                        selectedTextColor = NeonMint,
                        indicatorColor = NeonMint.copy(alpha = 0.15f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    ),
                    modifier = Modifier.testTag("nav_tracker")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.DASHBOARD -> {
                    val urgentList = allTasks.filter {
                        !it.isCompleted && (it.priority == "CRITICAL" || it.priority == "HIGH" || it.stage == "REVIEW")
                    }.take(5)

                    DashboardScreen(
                        stats = stats,
                        countdownText = countdownText,
                        urgentTasks = urgentList,
                        projects = allProjects,
                        teamMembers = viewModel.teamMembers,
                        recentActivities = recentActivities,
                        onSelectTask = { viewModel.selectTaskForDetail(it) },
                        onAdvanceStage = { viewModel.advanceTaskStage(it) },
                        onToggleComplete = { viewModel.toggleTaskComplete(it) },
                        onOpenCreateTask = { viewModel.openCreateTaskDialog() },
                        onOpenCreateProject = { viewModel.openCreateProjectDialog() },
                        onSelectTeamMember = { viewModel.selectTeamMember(it) },
                        onNavigateToBoard = { viewModel.selectTab(AppTab.BOARD) },
                        onNavigateToCollab = { viewModel.selectTab(AppTab.COLLAB) }
                    )
                }

                AppTab.BOARD -> {
                    BoardScreen(
                        tasks = filteredTasks,
                        projects = allProjects,
                        selectedProjectId = selectedProjectId,
                        selectedStage = selectedStage,
                        selectedPriority = selectedPriority,
                        searchQuery = searchQuery,
                        onSelectProject = { viewModel.setProjectFilter(it) },
                        onSelectStage = { viewModel.setStageFilter(it) },
                        onSelectPriority = { viewModel.setPriorityFilter(it) },
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onSelectTask = { viewModel.selectTaskForDetail(it) },
                        onAdvanceStage = { viewModel.advanceTaskStage(it) },
                        onToggleComplete = { viewModel.toggleTaskComplete(it) },
                        onOpenCreateTask = { viewModel.openCreateTaskDialog() }
                    )
                }

                AppTab.COLLAB -> {
                    CollaborationScreen(
                        messages = channelMessages,
                        activeChannel = activeChannel,
                        teamMembers = viewModel.teamMembers,
                        onSelectChannel = { viewModel.setActiveChannel(it) },
                        onSendMessage = { content, mention, attachType, attachTitle ->
                            viewModel.sendChatMessage(content, mention, attachType, attachTitle)
                        },
                        onSelectTeamMember = { viewModel.selectTeamMember(it) }
                    )
                }

                AppTab.TRACKER -> {
                    TrackerScreen(
                        projects = allProjects,
                        tasks = allTasks,
                        activities = recentActivities
                    )
                }
            }
        }
    }

    // Dialogs & Sheets
    if (showCreateTask) {
        CreateTaskDialog(
            projects = allProjects,
            teamMembers = viewModel.teamMembers,
            initialProjectId = selectedProjectId,
            onDismiss = { viewModel.closeCreateTaskDialog() },
            onCreateTask = { title, desc, projId, stage, priority, assignee, tags, minutes ->
                viewModel.createTask(title, desc, projId, stage, priority, assignee, tags, minutes)
            }
        )
    }

    if (showCreateProject) {
        CreateProjectDialog(
            onDismiss = { viewModel.closeCreateProjectDialog() },
            onCreateProject = { title, desc, category, views, color ->
                viewModel.createProject(title, desc, category, views, color)
            }
        )
    }

    selectedTaskForDetail?.let { task ->
        TaskDetailDialog(
            task = task,
            onDismiss = { viewModel.selectTaskForDetail(null) },
            onAdvanceStage = { viewModel.advanceTaskStage(task) },
            onToggleComplete = { viewModel.toggleTaskComplete(task) },
            onToggleChecklistItem = { idx -> viewModel.toggleChecklistItem(task, idx) },
            onDeleteTask = { viewModel.deleteTask(task.id) }
        )
    }

    selectedTeamMember?.let { member ->
        TeamMemberDialog(
            member = member,
            onDismiss = { viewModel.selectTeamMember(null) },
            onFilterByMember = { name ->
                viewModel.setSearchQuery(name)
                viewModel.selectTab(AppTab.BOARD)
            }
        )
    }

    if (showInstallGoogleDialog) {
        InstallGoogleDialog(
            onDismiss = { showInstallGoogleDialog = false }
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

