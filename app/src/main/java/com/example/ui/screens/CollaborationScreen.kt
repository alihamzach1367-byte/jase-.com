package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CollaborationMessageEntity
import com.example.data.model.TeamMember
import com.example.ui.components.AssigneeAvatar
import com.example.ui.theme.AmberGold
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CollaborationScreen(
    messages: List<CollaborationMessageEntity>,
    activeChannel: String,
    teamMembers: List<TeamMember>,
    onSelectChannel: (String) -> Unit,
    onSendMessage: (
        content: String,
        tagMention: String?,
        attachmentType: String?,
        attachmentTitle: String?
    ) -> Unit,
    onSelectTeamMember: (TeamMember) -> Unit,
    modifier: Modifier = Modifier
) {
    val channels = listOf("general", "reviews", "brainstorm", "approvals")
    var inputText by remember { mutableStateOf("") }
    var selectedAttachmentType by remember { mutableStateOf<String?>(null) }
    var selectedMention by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()

    // Auto-scroll to bottom on new message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("collaboration_screen")
    ) {
        // 1. Channel Tabs
        val channelIndex = channels.indexOf(activeChannel).coerceAtLeast(0)
        ScrollableTabRow(
            selectedTabIndex = channelIndex,
            containerColor = SurfaceCardElevated,
            contentColor = TikTokCyan,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[channelIndex]),
                    color = TikTokCyan,
                    height = 3.dp
                )
            },
            divider = {}
        ) {
            channels.forEachIndexed { index, channel ->
                val isSelected = channelIndex == index
                Tab(
                    selected = isSelected,
                    onClick = { onSelectChannel(channel) },
                    text = {
                        Text(
                            text = "#$channel",
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) TikTokCyan else TextSecondary
                        )
                    }
                )
            }
        }

        // 2. Team Active Roster Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(teamMembers) { member ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCard,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier.clickable { onSelectTeamMember(member) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            AssigneeAvatar(name = member.name, avatarColorHex = member.avatarColor, size = 22)
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (member.isOnline) NeonMint else TextMuted)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = member.name.split(" ").first(),
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 3. Messages Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isSelf = msg.senderName.contains("You", ignoreCase = true)
                MessageItemBubble(msg = msg, isSelf = isSelf)
            }
        }

        // 4. Quick Mentions & Attachment Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCardElevated)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Mentions:", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)

                teamMembers.take(4).forEach { member ->
                    val handle = member.handle
                    val isPicked = selectedMention == handle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isPicked) TikTokCyan.copy(alpha = 0.25f) else SurfaceCard,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isPicked) TikTokCyan else SurfaceBorder
                        ),
                        modifier = Modifier.clickable {
                            selectedMention = if (isPicked) null else handle
                            if (!isPicked && !inputText.contains(handle)) {
                                inputText = "$handle $inputText"
                            }
                        }
                    ) {
                        Text(
                            text = handle,
                            color = if (isPicked) TikTokCyan else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Quick Media Mock Tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Attach:", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)

                val attachmentOptions = listOf("VIDEO_CUT" to "Cut v2", "AUDIO_SYNC" to "Audio Hook", "METRICS" to "Score 88%")
                attachmentOptions.forEach { (type, label) ->
                    val isSelected = selectedAttachmentType == type
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) TikTokMagenta.copy(alpha = 0.25f) else SurfaceCard,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) TikTokMagenta else SurfaceBorder
                        ),
                        modifier = Modifier.clickable {
                            selectedAttachmentType = if (isSelected) null else type
                        }
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) TikTokMagenta else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask @team about cuts, hooks, drop time...", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    maxLines = 2,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TikTokCyan,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            val attachmentTitle = when (selectedAttachmentType) {
                                "VIDEO_CUT" -> "Cut_Preview_4K.mp4 (0:05)"
                                "AUDIO_SYNC" -> "Hook_128BPM_Stem.wav"
                                "METRICS" -> "Estimated Retention: 86%"
                                else -> null
                            }
                            onSendMessage(inputText, selectedMention, selectedAttachmentType, attachmentTitle)
                            inputText = ""
                            selectedAttachmentType = null
                            selectedMention = null
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(TikTokCyan)
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp)) // clearance for bottom navigation
        }
    }
}

@Composable
fun MessageItemBubble(msg: CollaborationMessageEntity, isSelf: Boolean) {
    val formatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val timeStr = remember(msg.timestamp) { formatter.format(Date(msg.timestamp)) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
    ) {
        if (!isSelf) {
            AssigneeAvatar(name = msg.senderName, avatarColorHex = msg.senderAvatarColor, size = 32)
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = msg.senderName,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SurfaceCardElevated
                ) {
                    Text(
                        text = msg.senderRole,
                        color = TikTokCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = timeStr,
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelf) TikTokCyan.copy(alpha = 0.2f) else SurfaceCard
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSelf) TikTokCyan.copy(alpha = 0.4f) else SurfaceBorder
                )
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Render message text with highlighted mentions
                    val annotated = buildAnnotatedString {
                        val words = msg.content.split(" ")
                        words.forEachIndexed { idx, word ->
                            if (word.startsWith("@")) {
                                withStyle(SpanStyle(color = TikTokCyan, fontWeight = FontWeight.Bold)) {
                                    append(word)
                                }
                            } else {
                                append(word)
                            }
                            if (idx < words.size - 1) append(" ")
                        }
                    }

                    Text(
                        text = annotated,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    // Attachment Card if present
                    if (msg.attachmentType != null && msg.attachmentTitle != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AttachmentPreviewBox(type = msg.attachmentType, title = msg.attachmentTitle)
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentPreviewBox(type: String, title: String) {
    val (icon, accent) = when (type) {
        "VIDEO_CUT" -> Icons.Filled.PlayCircle to TikTokMagenta
        "AUDIO_SYNC" -> Icons.Filled.Audiotrack to AmberGold
        "METRICS" -> Icons.Filled.BarChart to NeonMint
        else -> Icons.Filled.VideoFile to TikTokCyan
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceCardElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap to inspect asset",
                    color = TextMuted,
                    fontSize = 9.sp
                )
            }
        }
    }
}
