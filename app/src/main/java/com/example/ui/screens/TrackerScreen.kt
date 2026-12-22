package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityLogEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskStage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.NeonMint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusEditing
import com.example.ui.theme.StatusFilming
import com.example.ui.theme.StatusIdeation
import com.example.ui.theme.StatusPublished
import com.example.ui.theme.StatusReview
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokMagenta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrackerScreen(
    projects: List<ProjectEntity>,
    tasks: List<TaskEntity>,
    activities: List<ActivityLogEntity>,
    modifier: Modifier = Modifier
) {
    val totalTasks = tasks.size
    val ideationCount = tasks.count { it.stage.equals("IDEATION", ignoreCase = true) }
    val filmingCount = tasks.count { it.stage.equals("FILMING", ignoreCase = true) }
    val editingCount = tasks.count { it.stage.equals("EDITING", ignoreCase = true) }
    val reviewCount = tasks.count { it.stage.equals("REVIEW", ignoreCase = true) }
    val publishedCount = tasks.count { it.stage.equals("PUBLISHED", ignoreCase = true) || it.isCompleted }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("tracker_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. TikTok Algorithm Readiness Scorecard
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, TikTokCyan.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.FlashOn, contentDescription = null, tint = TikTokCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ALGORITHM VIRAL SCORE",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NeonMint.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "92% OPTIMAL",
                                color = NeonMint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AlgorithmMetricRow(title = "Hook Retention (First 3s)", percent = 94, icon = Icons.Filled.Speed, color = TikTokMagenta)
                    Spacer(modifier = Modifier.height(8.dp))
                    AlgorithmMetricRow(title = "Trending Audio Beat Match", percent = 96, icon = Icons.Filled.Hearing, color = TikTokCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    AlgorithmMetricRow(title = "Kinetic Captions Contrast", percent = 89, icon = Icons.Filled.TextFields, color = AmberGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    AlgorithmMetricRow(title = "Pacing & Jump-Cut Density", percent = 91, icon = Icons.AutoMirrored.Filled.TrendingUp, color = NeonMint)
                }
            }
        }

        // 2. Sprint Pipeline Funnel Distribution
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PIPELINE STAGE DISTRIBUTION",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$totalTasks total tasks across all project workflows",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Segmented horizontal progress
                    if (totalTasks > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            if (ideationCount > 0) Box(modifier = Modifier.weight(ideationCount.toFloat()).background(StatusIdeation))
                            if (filmingCount > 0) Box(modifier = Modifier.weight(filmingCount.toFloat()).background(StatusFilming))
                            if (editingCount > 0) Box(modifier = Modifier.weight(editingCount.toFloat()).background(StatusEditing))
                            if (reviewCount > 0) Box(modifier = Modifier.weight(reviewCount.toFloat()).background(StatusReview))
                            if (publishedCount > 0) Box(modifier = Modifier.weight(publishedCount.toFloat()).background(StatusPublished))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StageStatPill("Ideation", ideationCount, StatusIdeation)
                        StageStatPill("Filming", filmingCount, StatusFilming)
                        StageStatPill("Editing", editingCount, StatusEditing)
                        StageStatPill("Review", reviewCount, StatusReview)
                        StageStatPill("Published", publishedCount, StatusPublished)
                    }
                }
            }
        }

        // 3. Project Milestones & Real-time Tracking
        item {
            Text(
                text = "CAMPAIGN MILESTONES",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }

        items(projects) { project ->
            ProjectHealthCard(project = project)
        }

        // 4. Real-Time Audit Log Feed
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.History, contentDescription = null, tint = TikTokCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "REAL-TIME SPRINT AUDIT TRAIL",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(activities) { activity ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCardElevated),
                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
            ) {
                val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                val timeStr = timeFormat.format(Date(activity.timestamp))

                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (activity.badgeType) {
                                    "APPROVAL" -> NeonMint
                                    "DROP" -> TikTokMagenta
                                    else -> TikTokCyan
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = activity.userName,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = timeStr,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activity.actionText,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlgorithmMetricRow(
    title: String,
    percent: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, color = TextSecondary, fontSize = 12.sp)
            }
            Text(text = "$percent%", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = SurfaceBorder
        )
    }
}

@Composable
fun StageStatPill(name: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "$count", color = color, fontSize = 14.sp, fontWeight = FontWeight.Black)
        Text(text = name, color = TextMuted, fontSize = 10.sp)
    }
}
