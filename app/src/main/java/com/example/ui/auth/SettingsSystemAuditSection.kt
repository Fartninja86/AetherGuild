package com.example.ui.auth

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AetherAiEngine
import com.example.data.AuditLogEntry
import com.example.data.AuditSeverity
import com.example.data.DevicePerformanceManager
import com.example.data.ExternalStorageCacheManager
import com.example.data.GraphicsPerformanceState
import com.example.data.SystemAuditReport
import com.example.data.SystemHealthAuditManager
import com.example.model.HeroProfile
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSystemAuditSection(
    savedHero: HeroProfile?,
    isGuest: Boolean,
    perfState: GraphicsPerformanceState,
    voiceError: String? = null,
    musicMuted: Boolean = false,
    externalReport: SystemAuditReport? = null,
    onAuditReportUpdated: ((SystemAuditReport) -> Unit)? = null,
    onHdTexturesRepaired: (() -> Unit)? = null
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val auditManager = remember(ctx) { SystemHealthAuditManager(ctx) }
    val storageManager = remember(ctx) { ExternalStorageCacheManager(ctx) }
    val perfManager = remember(ctx) { DevicePerformanceManager(ctx) }
    val aiEngine = remember { AetherAiEngine() }

    var latestReport by remember(externalReport) {
        mutableStateOf(externalReport ?: auditManager.loadLocalAuditHistory().firstOrNull())
    }
    var localHistory by remember { mutableStateOf(auditManager.loadLocalAuditHistory()) }
    var cloudHistory by remember(isGuest) { mutableStateOf<List<AuditLogEntry>>(emptyList()) }
    var auditBusy by remember { mutableStateOf(false) }
    var progressValue by remember { mutableFloatStateOf(0f) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var showErrorLog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (latestReport == null) {
            val initial = auditManager.runDeterministicAuditAndRepair(
                perfManager = perfManager,
                storageManager = storageManager,
                savedHero = savedHero,
                isGuest = isGuest,
                voiceError = voiceError,
                musicMuted = musicMuted
            )
            latestReport = initial
            localHistory = auditManager.loadLocalAuditHistory()
            onAuditReportUpdated?.invoke(initial)
        }
        if (!isGuest && savedHero != null && savedHero.userId.isNotBlank()) {
            auditManager.fetchRecentCloudAuditLogs(savedHero.userId, limit = 5L).onSuccess {
                cloudHistory = it
            }
        }
    }

    val activeReport = latestReport

    Surface(
        color = ObsidianBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                activeReport == null -> ObsidianOutline
                activeReport.warningCount > 0 -> GuildGold.copy(alpha = 0.75f)
                else -> EmeraldSage.copy(alpha = 0.75f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_system_audit_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.HealthAndSafety,
                    contentDescription = null,
                    tint = EmeraldSage,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Intelligent System Audit & Repair",
                    style = MaterialTheme.typography.titleSmall,
                    color = GuildGold
                )
            }

            if (activeReport != null) {
                Text(
                    text = activeReport.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (activeReport.warningCount > 0) GuildGold else EmeraldSage,
                    fontWeight = FontWeight.Medium
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeReport.issues.forEach { issue ->
                        val chipColor = when (issue.severity) {
                            AuditSeverity.HEALTHY -> EmeraldSage
                            AuditSeverity.REPAIRED -> AetherCyan
                            AuditSeverity.WARNING -> GuildGold
                            AuditSeverity.ERROR -> EmberCoral
                        }
                        Surface(
                            color = chipColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, chipColor.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "${issue.subsystem.label}: ${issue.severity.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = chipColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (activeReport.aiDiagnosis.isNotBlank()) {
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AetherCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "AI Diagnostic Insight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AetherCyan
                                )
                            }
                            Text(
                                text = activeReport.aiDiagnosis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (activeReport.aiRecommendedAction.isNotBlank()) {
                                Text(
                                    text = "Workaround: ${activeReport.aiRecommendedAction}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuildGold
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Scanning hardware, Vulkan/OpenGL ES 3.0 fallback, SD cache, and save integrity...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                enabled = !auditBusy,
                onClick = {
                    auditBusy = true
                    progressValue = 0.25f
                    statusText = "Auditing graphics, 500 MB storage pool, HD pack, save & voice..."
                    scope.launch {
                        val deterministic = auditManager.runDeterministicAuditAndRepair(
                            perfManager = perfManager,
                            storageManager = storageManager,
                            savedHero = savedHero,
                            isGuest = isGuest,
                            voiceError = voiceError,
                            musicMuted = musicMuted
                        )
                        latestReport = deterministic
                        progressValue = 0.65f
                        statusText = "Running intelligent AI root-cause check..."
                        val enriched = auditManager.enrichWithAiDiagnosis(
                            report = deterministic,
                            aiEngine = aiEngine,
                            perfManager = perfManager
                        )
                        latestReport = enriched
                        localHistory = auditManager.loadLocalAuditHistory()
                        onAuditReportUpdated?.invoke(enriched)
                        statusText = enriched.summary
                        progressValue = 1f
                        auditBusy = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("settings_run_ai_audit_button")
            ) {
                Icon(Icons.Rounded.BuildCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Run Intelligent Audit & Auto-Repair",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isGuest) {
                OutlinedButton(
                    enabled = !auditBusy && activeReport != null,
                    onClick = {
                        val reportToSend = activeReport ?: return@OutlinedButton
                        auditBusy = true
                        progressValue = 0.1f
                        statusText = "Sending audit log & repairing Firestore storage..."
                        scope.launch {
                            val res = auditManager.sendAuditLogAndRepairFirestoreStorage(
                                report = reportToSend,
                                perfManager = perfManager,
                                storageManager = storageManager
                            ) { p, msg ->
                                progressValue = p
                                statusText = msg
                            }
                            res.onSuccess { outcome ->
                                latestReport = outcome.report
                                localHistory = auditManager.loadLocalAuditHistory()
                                onAuditReportUpdated?.invoke(outcome.report)
                                onHdTexturesRepaired?.invoke()
                                val uid = savedHero?.userId.orEmpty()
                                if (uid.isNotBlank()) {
                                    auditManager.fetchRecentCloudAuditLogs(uid, limit = 5L).onSuccess {
                                        cloudHistory = it
                                    }
                                }
                                statusText = "Sent Log (${outcome.auditLogId.take(8)}) • ${outcome.hdRepairNote}"
                            }.onFailure { err ->
                                statusText = "Cloud repair failed: ${err.localizedMessage ?: "Check network & Google Sign-In"}"
                            }
                            auditBusy = false
                        }
                    },
                    border = BorderStroke(1.2.dp, EmeraldSage.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_send_repair_firestore_button")
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmeraldSage)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Send Audit Log & Repair Firestore Storage",
                        color = EmeraldSage,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = "Sign in with Google above to sync audit logs and repair HD assets via Firestore.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherCyan
                )
            }

            if (auditBusy) {
                LinearProgressIndicator(
                    progress = { progressValue.coerceIn(0f, 1f) },
                    color = AetherCyan,
                    trackColor = ObsidianSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            }

            if (!statusText.isNullOrBlank()) {
                Text(
                    text = statusText.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (statusText!!.contains("failed", ignoreCase = true)) EmberCoral else EmeraldSage
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    enabled = activeReport != null,
                    onClick = {
                        val text = activeReport?.toShareableReportText().orEmpty()
                        if (text.isNotBlank()) {
                            runCatching {
                                val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(ClipData.newPlainText("Riftborn Audit Report", text))
                            }
                            statusText = "Diagnostic report copied — paste in chat anytime for AI follow-up fixes."
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_copy_audit_report_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = AetherCyan)
                    Spacer(Modifier.width(6.dp))
                    Text("Copy Report", color = AetherCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = { showErrorLog = !showErrorLog },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_toggle_audit_log_button")
                ) {
                    Icon(
                        imageVector = if (showErrorLog) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = GuildGold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Error Log (${localHistory.size})", color = GuildGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            val logPanelContent: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    activeReport?.issues?.forEach { issue ->
                        Surface(
                            color = ObsidianSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "[${issue.severity.label}] ${issue.subsystem.label} — ${issue.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when (issue.severity) {
                                        AuditSeverity.HEALTHY -> EmeraldSage
                                        AuditSeverity.REPAIRED -> AetherCyan
                                        AuditSeverity.WARNING -> GuildGold
                                        AuditSeverity.ERROR -> EmberCoral
                                    }
                                )
                                Text(
                                    text = issue.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!issue.workaroundApplied.isNullOrBlank()) {
                                    Text(
                                        text = "Workaround: ${issue.workaroundApplied}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                            }
                        }
                    }

                    if (cloudHistory.isNotEmpty()) {
                        Text(
                            text = "Recent Cloud Audit Logs (Firestore)",
                            style = MaterialTheme.typography.labelMedium,
                            color = AetherCyan
                        )
                        cloudHistory.take(3).forEach { entry ->
                            Surface(
                                color = ObsidianSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${entry.graphicsApi} • HD ${entry.hdPackSyncedCount}/18 • Fixed ${entry.repairedCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSage
                                    )
                                    Text(
                                        text = entry.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (perfState.animationsEnabled) {
                AnimatedVisibility(visible = showErrorLog) {
                    logPanelContent()
                }
            } else if (showErrorLog) {
                logPanelContent()
            }
        }
    }
}
