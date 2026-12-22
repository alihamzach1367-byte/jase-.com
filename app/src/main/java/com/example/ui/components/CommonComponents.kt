package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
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

@Composable
fun StageBadge(stageName: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (stageName.uppercase()) {
        "IDEATION" -> StatusIdeation.copy(alpha = 0.2f) to StatusIdeation
        "FILMING" -> StatusFilming.copy(alpha = 0.2f) to StatusFilming
        "EDITING" -> StatusEditing.copy(alpha = 0.2f) to StatusEditing
        "REVIEW" -> StatusReview.copy(alpha = 0.2f) to StatusReview
        "PUBLISHED" -> StatusPublished.copy(alpha = 0.2f) to StatusPublished
        else -> SurfaceBorder to TextSecondary
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Text(
            text = stageName.uppercase(),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun PriorityBadge(priorityName: String, modifier: Modifier = Modifier) {
    val color = when (priorityName.uppercase()) {
        "CRITICAL" -> TikTokMagenta
        "HIGH" -> AmberGold
        "MEDIUM" -> TikTokCyan
        else -> TextMuted
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = priorityName.uppercase(),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AssigneeAvatar(
    name: String,
    avatarColorHex: String,
    modifier: Modifier = Modifier,
    size: Int = 32
) {
    val color = try {
        Color(android.graphics.Color.parseColor(avatarColorHex))
    } catch (e: Exception) {
        TikTokCyan
    }

    val initials = name.split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .ifEmpty { "J" }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, ObsidianBg, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size / 2.4).sp
        )
    }
}

@Composable
fun LiveDropBadge(countdownText: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCardElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, TikTokMagenta.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(TikTokMagenta)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "NEXT DROP: ",
                color = TikTokMagenta,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = countdownText,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TaskCardItem(
    task: TaskEntity,
    onClick: () -> Unit,
    onAdvanceStage: () -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isComplete = task.isCompleted || task.stage.equals("PUBLISHED", ignoreCase = true)
    val cardBorderColor by animateColorAsState(
        targetValue = if (isComplete) NeonMint.copy(alpha = 0.4f) else SurfaceBorder,
        label = "cardBorder"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, cardBorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Priority, Stage and Complete Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StageBadge(stageName = task.stage)
                    PriorityBadge(priorityName = task.priority)
                }

                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.size(28.dp).testTag("toggle_complete_${task.id}")
                ) {
                    Icon(
                        imageVector = if (isComplete) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = "Toggle Complete",
                        tint = if (isComplete) NeonMint else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = task.title,
                color = if (isComplete) TextMuted else TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (task.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtasks checklist progress bar
            val progress = if (task.subtasksCount > 0) {
                task.completedSubtasksCount.toFloat() / task.subtasksCount.toFloat()
            } else 0f

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (progress >= 1f) NeonMint else TikTokCyan,
                    trackColor = SurfaceBorder
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${task.completedSubtasksCount}/${task.subtasksCount}",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom row: Assignee, Tags, and Fast Stage Step Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssigneeAvatar(
                        name = task.assignedMemberName,
                        avatarColorHex = task.assignedMemberAvatarColor,
                        size = 24
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = task.assignedMemberName,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Quick next stage progression action
                val currentStageEnum = TaskStage.entries.find { it.name.equals(task.stage, ignoreCase = true) }
                val nextStage = currentStageEnum?.next()

                if (nextStage != null) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onAdvanceStage)
                            .testTag("advance_stage_${task.id}"),
                        color = SurfaceCardElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, TikTokCyan.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "→ ${nextStage.displayName}",
                                color = TikTokCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Published",
                            tint = NeonMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Published",
                            color = NeonMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
