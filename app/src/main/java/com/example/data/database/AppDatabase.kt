package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.ActivityLogDao
import com.example.data.dao.CollaborationDao
import com.example.data.dao.ProjectDao
import com.example.data.dao.TaskDao
import com.example.data.model.ActivityLogEntity
import com.example.data.model.CollaborationMessageEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProjectEntity::class,
        TaskEntity::class,
        CollaborationMessageEntity::class,
        ActivityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao
    abstract fun collaborationDao(): CollaborationDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jase_studio_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }
        }

        private suspend fun populateInitialData(database: AppDatabase) {
            val now = System.currentTimeMillis()
            val hour = 3600 * 1000L

            // 1. Projects
            val projects = listOf(
                ProjectEntity(
                    id = 1,
                    title = "Viral Summer Sound Sprint",
                    description = "Syncing trending 128BPM audio with high-octane jump cuts and UGC creator hooks.",
                    category = "Viral Sound Sprint",
                    status = "RUSH",
                    targetViews = 2_500_000,
                    currentViews = 1_840_000,
                    targetDropDate = now + (4 * hour),
                    colorHex = "#00F2FE",
                    createdAt = now - (24 * hour)
                ),
                ProjectEntity(
                    id = 2,
                    title = "GlowUp Skincare Sponsored Series",
                    description = "3-part sponsored review testing micro-dropper serum with 4K macro camera textures.",
                    category = "Sponsor Deal",
                    status = "IN_REVIEW",
                    targetViews = 850_000,
                    currentViews = 420_000,
                    targetDropDate = now + (18 * hour),
                    colorHex = "#FE2C55",
                    createdAt = now - (48 * hour)
                ),
                ProjectEntity(
                    id = 3,
                    title = "Studio Tech Behind-The-Scenes",
                    description = "Showing how our 5-person agency shoots 20 TikToks a week with zero burnout.",
                    category = "Creator Series",
                    status = "ACTIVE",
                    targetViews = 1_200_000,
                    currentViews = 280_000,
                    targetDropDate = now + (48 * hour),
                    colorHex = "#8A2BE2",
                    createdAt = now - (12 * hour)
                ),
                ProjectEntity(
                    id = 4,
                    title = "Daily Quick Comedy Skits",
                    description = "15-second fast paced relatable creator office moments.",
                    category = "Daily Vlogs",
                    status = "ACTIVE",
                    targetViews = 650_000,
                    currentViews = 150_000,
                    targetDropDate = now + (72 * hour),
                    colorHex = "#00E676",
                    createdAt = now - (6 * hour)
                )
            )
            database.projectDao().insertAll(projects)

            // 2. Tasks
            val tasks = listOf(
                TaskEntity(
                    id = 1,
                    projectId = 1,
                    title = "Hook Retake: First 3s Zoom & Sound FX",
                    description = "Refilm the opening question with wide-angle dynamic punch-in and bass drop whoosh.",
                    stage = "REVIEW",
                    priority = "CRITICAL",
                    assignedMemberName = "Maya Lin",
                    assignedMemberRole = "Senior Video Editor",
                    assignedMemberAvatarColor = "#FE2C55",
                    tags = "#Hook, #CapCut, #AudioSync",
                    dueDate = now + (2 * hour),
                    estimatedMinutes = 35,
                    isCompleted = false,
                    subtasksCount = 4,
                    completedSubtasksCount = 3,
                    checklistJson = "Match BPM to audio:true,Add camera shake:true,Color grade 4k:true,Final sound mix:false",
                    updatedAt = now - (15 * 60 * 1000)
                ),
                TaskEntity(
                    id = 2,
                    projectId = 1,
                    title = "CapCut Kinetic Captions & Pop-Up Stickers",
                    description = "Export animated word-by-word highlighted text overlay in neon yellow and cyan.",
                    stage = "EDITING",
                    priority = "HIGH",
                    assignedMemberName = "Elena Vance",
                    assignedMemberRole = "Motion Graphics",
                    assignedMemberAvatarColor = "#00F2FE",
                    tags = "#Captions, #Typography, #FX",
                    dueDate = now + (3 * hour),
                    estimatedMinutes = 40,
                    isCompleted = false,
                    subtasksCount = 3,
                    completedSubtasksCount = 2,
                    checklistJson = "Font sizing review:true,Highlight color pass:true,Sound tick alignment:false",
                    updatedAt = now - (35 * 60 * 1000)
                ),
                TaskEntity(
                    id = 3,
                    projectId = 2,
                    title = "Client Brand Compliance & Logo Check",
                    description = "Ensure GlowUp disclaimer is visible at 0:02 and sponsor link pinned to comments.",
                    stage = "REVIEW",
                    priority = "HIGH",
                    assignedMemberName = "Alex Rivera",
                    assignedMemberRole = "Creative Director",
                    assignedMemberAvatarColor = "#FFB300",
                    tags = "#Sponsor, #Legal, #BrandDeal",
                    dueDate = now + (8 * hour),
                    estimatedMinutes = 20,
                    isCompleted = false,
                    subtasksCount = 2,
                    completedSubtasksCount = 1,
                    checklistJson = "Brand guidelines match:true,Client approval signoff:false",
                    updatedAt = now - (2 * hour)
                ),
                TaskEntity(
                    id = 4,
                    projectId = 1,
                    title = "Schedule 7:00 PM Peak Hour Drop & Cover Pin",
                    description = "Pick high-contrast thumbnail with 3-word bold curiosity title.",
                    stage = "FILMING",
                    priority = "CRITICAL",
                    assignedMemberName = "Jase Miller",
                    assignedMemberRole = "Lead Creator",
                    assignedMemberAvatarColor = "#8A2BE2",
                    tags = "#Drop, #Algorithm, #Thumbnail",
                    dueDate = now + (4 * hour),
                    estimatedMinutes = 15,
                    isCompleted = false,
                    subtasksCount = 3,
                    completedSubtasksCount = 1,
                    checklistJson = "Frame freeze cover:true,Write pinned comment:false,Post teaser story:false",
                    updatedAt = now - (50 * 60 * 1000)
                ),
                TaskEntity(
                    id = 5,
                    projectId = 3,
                    title = "Scripting: 5 Viral Hooks for Desk Tour",
                    description = "Draft fast 5-second A/B test hooks addressing gear budget and camera lighting.",
                    stage = "IDEATION",
                    priority = "MEDIUM",
                    assignedMemberName = "Jase Miller",
                    assignedMemberRole = "Lead Creator",
                    assignedMemberAvatarColor = "#8A2BE2",
                    tags = "#Script, #HookTesting, #BTS",
                    dueDate = now + (24 * hour),
                    estimatedMinutes = 50,
                    isCompleted = false,
                    subtasksCount = 5,
                    completedSubtasksCount = 2,
                    checklistJson = "Hook 1 Price Shock:true,Hook 2 Mistake Callout:true,Hook 3 Secret Lighting:false,Hook 4 LUT reveal:false,Hook 5 CTA:false",
                    updatedAt = now - (3 * hour)
                ),
                TaskEntity(
                    id = 6,
                    projectId = 2,
                    title = "Macro Serum B-Roll with Neon Rim Lighting",
                    description = "Use 100mm macro probe lens to shoot texture drips and glass reflection in 60fps slow-mo.",
                    stage = "FILMING",
                    priority = "HIGH",
                    assignedMemberName = "Jordan King",
                    assignedMemberRole = "Cinematographer",
                    assignedMemberAvatarColor = "#00E676",
                    tags = "#BRoll, #4K60, #Lighting",
                    dueDate = now + (10 * hour),
                    estimatedMinutes = 60,
                    isCompleted = false,
                    subtasksCount = 3,
                    completedSubtasksCount = 2,
                    checklistJson = "Clean pipette shots:true,Skin texture test:true,Backlight halo cut:false",
                    updatedAt = now - (4 * hour)
                ),
                TaskEntity(
                    id = 7,
                    projectId = 1,
                    title = "Trending Audio Beat Licensing & Stem Export",
                    description = "Verify commercial sound clearance for TikTok sound library.",
                    stage = "PUBLISHED",
                    priority = "LOW",
                    assignedMemberName = "Maya Lin",
                    assignedMemberRole = "Senior Video Editor",
                    assignedMemberAvatarColor = "#FE2C55",
                    tags = "#Audio, #Copyright, #Published",
                    dueDate = now - (12 * hour),
                    estimatedMinutes = 25,
                    isCompleted = true,
                    subtasksCount = 2,
                    completedSubtasksCount = 2,
                    checklistJson = "Verify rights:true,Mix stereo stem:true",
                    updatedAt = now - (10 * hour)
                )
            )
            database.taskDao().insertAll(tasks)

            // 3. Collaboration Messages
            val messages = listOf(
                CollaborationMessageEntity(
                    id = 1,
                    projectId = 1,
                    channel = "general",
                    senderName = "Jase Miller",
                    senderRole = "Lead Creator",
                    senderAvatarColor = "#8A2BE2",
                    content = "Hey team! Viral Summer Sprint drops at 7 PM sharp. @Maya how does the opening 3-second hook cut look?",
                    tagMention = "@Maya",
                    attachmentType = null,
                    timestamp = now - (90 * 60 * 1000)
                ),
                CollaborationMessageEntity(
                    id = 2,
                    projectId = 1,
                    channel = "general",
                    senderName = "Maya Lin",
                    senderRole = "Senior Video Editor",
                    senderAvatarColor = "#FE2C55",
                    content = "Just uploaded Cut_v2! Added a bass riser and punch-in zoom right as the question drops. Watch retention spike!",
                    tagMention = "@Jase",
                    attachmentType = "VIDEO_CUT",
                    attachmentTitle = "Cut_v2_HookPreview.mp4 (0:04)",
                    timestamp = now - (45 * 60 * 1000)
                ),
                CollaborationMessageEntity(
                    id = 3,
                    projectId = 1,
                    channel = "general",
                    senderName = "Alex Rivera",
                    senderRole = "Creative Director",
                    senderAvatarColor = "#FFB300",
                    content = "Cut_v2 hook pacing is insanely clean. Retention score is easily 85%+. Approved for final audio master.",
                    tagMention = null,
                    attachmentType = "METRICS",
                    attachmentTitle = "Retention Forecast: 88% / 2.4M Views",
                    timestamp = now - (20 * 60 * 1000)
                ),
                CollaborationMessageEntity(
                    id = 4,
                    projectId = 2,
                    channel = "reviews",
                    senderName = "Elena Vance",
                    senderRole = "Motion Graphics",
                    senderAvatarColor = "#00F2FE",
                    content = "GlowUp kinetic captions are dialed in with their signature teal brand shade. Ready for legal check.",
                    tagMention = "@Alex",
                    attachmentType = "HOOK_TEST",
                    attachmentTitle = "Caption_Style_Preview.png",
                    timestamp = now - (15 * 60 * 1000)
                )
            )
            database.collaborationDao().insertAll(messages)

            // 4. Activity Logs
            val activities = listOf(
                ActivityLogEntity(
                    id = 1,
                    projectId = 1,
                    userName = "Maya Lin",
                    actionText = "Moved 'Hook Retake' to REVIEW stage",
                    badgeType = "STAGE",
                    timestamp = now - (15 * 60 * 1000)
                ),
                ActivityLogEntity(
                    id = 2,
                    projectId = 1,
                    userName = "Alex Rivera",
                    actionText = "Approved Cut_v2 retention pacing",
                    badgeType = "APPROVAL",
                    timestamp = now - (20 * 60 * 1000)
                ),
                ActivityLogEntity(
                    id = 3,
                    projectId = 2,
                    userName = "Elena Vance",
                    actionText = "Updated checklist for GlowUp captions",
                    badgeType = "STAGE",
                    timestamp = now - (35 * 60 * 1000)
                ),
                ActivityLogEntity(
                    id = 4,
                    projectId = 1,
                    userName = "Jase Miller",
                    actionText = "Scheduled peak hour drop for 7:00 PM",
                    badgeType = "DROP",
                    timestamp = now - (50 * 60 * 1000)
                )
            )
            database.activityLogDao().insertAll(activities)
        }
    }
}
