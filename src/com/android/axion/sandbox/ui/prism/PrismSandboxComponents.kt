/*
 * Copyright (C) 2026 NEXTAOSP
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.axion.sandbox.ui.prism

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import org.prismengine.core.ControlRecipe
import org.prismengine.core.ControlStyle
import org.prismengine.core.LocalPrismAppearance
import org.prismengine.core.LocalPrismRecipe
import org.prismengine.core.ParametricSwitch
import org.prismengine.core.TextScope

@Composable
fun prismCardShape(top: Boolean = true, bottom: Boolean = true): RoundedCornerShape {
    val appearance = LocalPrismAppearance.current
    val isAngular = LocalPrismRecipe.current.controls == ControlStyle.AngularFlat
    if (isAngular) return RoundedCornerShape(0.dp)
    val outer = appearance.corner.coerceAtLeast(16).dp
    val inner = 4.dp
    return RoundedCornerShape(
        topStart = if (top) outer else inner,
        topEnd = if (top) outer else inner,
        bottomStart = if (bottom) outer else inner,
        bottomEnd = if (bottom) outer else inner
    )
}

@Composable
fun prismCardBorder(): BorderStroke {
    val isAngular = LocalPrismRecipe.current.controls == ControlStyle.AngularFlat
    val colors = MaterialTheme.colorScheme
    return if (isAngular) {
        BorderStroke(1.5.dp, colors.outlineVariant)
    } else {
        BorderStroke(0.5.dp, colors.outlineVariant.copy(alpha = 0.35f))
    }
}

@Composable
fun prismCardContainerColor(): Color {
    val isAngular = LocalPrismRecipe.current.controls == ControlStyle.AngularFlat
    val colors = MaterialTheme.colorScheme
    return if (isAngular) colors.surface else colors.surfaceBright
}

@Composable
fun PrismBackButton(
    onClick: () -> Unit,
    contentDescription: String? = null
) {
    val isAngular = LocalPrismRecipe.current.controls == ControlStyle.AngularFlat
    FilledTonalIconButton(
        onClick = onClick,
        shape = if (isAngular) RoundedCornerShape(4.dp) else CircleShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = prismCardContainerColor(),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = contentDescription
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrismLargeTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    navigationIcon: @Composable () -> Unit = {},
    titleContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val appearance = LocalPrismAppearance.current
    val bg = MaterialTheme.colorScheme.background
    LargeTopAppBar(
        title = {
            if (titleContent != null) {
                titleContent()
            } else {
                Text(
                    text = appearance.text.apply(title, TextScope.Heading),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = bg,
            scrolledContainerColor = bg
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrismSandboxScaffold(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PrismLargeTopBar(
                title = title,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    Box(modifier = Modifier.padding(start = 8.dp)) {
                        PrismBackButton(onClick = onBackClick)
                    }
                },
                actions = actions
            )
        },
        content = content
    )
}

class PrismPreferenceGroupScope {
    internal val entries = mutableListOf<@Composable () -> Unit>()

    fun item(content: @Composable () -> Unit) {
        entries.add(content)
    }
}

@Composable
fun PrismPreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    collapsible: Boolean = false,
    initiallyExpanded: Boolean = true,
    content: PrismPreferenceGroupScope.() -> Unit
) {
    val appearance = LocalPrismAppearance.current
    val scope = PrismPreferenceGroupScope().apply(content)
    if (scope.entries.isEmpty()) return

    var expanded by remember(title, initiallyExpanded) {
        mutableStateOf(if (collapsible) initiallyExpanded else true)
    }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "prismGroupChevron"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize()
    ) {
        if (!title.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (collapsible) Modifier.clickable { expanded = !expanded }
                        else Modifier
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appearance.text.apply(title, TextScope.Heading),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (collapsible) {
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = rotation }
                    )
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                scope.entries.forEachIndexed { index, entry ->
                    val shape = prismCardShape(
                        top = index == 0,
                        bottom = index == scope.entries.lastIndex
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = shape,
                        color = prismCardContainerColor(),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = prismCardBorder()
                    ) {
                        entry()
                    }
                }
            }
        }
    }
}

@Composable
fun PrismSwitchControl(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    titleForA11y: String,
    enabled: Boolean = true
) {
    val recipe = LocalPrismRecipe.current
    val colors = MaterialTheme.colorScheme
    val useNativeExpressive =
        recipe.controlRecipe == null && recipe.controls == ControlStyle.Expressive

    if (useNativeExpressive) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = colors.outline,
                uncheckedTrackColor = colors.surfaceContainerHighest,
                uncheckedBorderColor = colors.outline,
            )
        )
    } else {
        val effectiveRecipe = recipe.controlRecipe ?: ControlRecipe.fromStyle(recipe.controls)
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    interactionSource = interactionSource,
                    onValueChange = onCheckedChange
                )
                .semantics { contentDescription = titleForA11y }
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            ParametricSwitch(
                checked = checked,
                enabled = enabled,
                recipe = effectiveRecipe.switch,
                pressed = pressed
            )
        }
    }
}

@Composable
fun PrismBasePreference(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    customIcon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val appearance = LocalPrismAppearance.current
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(enabled = enabled, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (customIcon != null) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                customIcon()
            }
        } else if (icon != null) {
            val isAngular = LocalPrismRecipe.current.controls == ControlStyle.AngularFlat
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(if (isAngular) RoundedCornerShape(4.dp) else CircleShape)
                    .background(colors.primaryContainer.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = appearance.text.apply(title, TextScope.Title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface.copy(alpha = if (enabled) 1f else 0.45f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!summary.isNullOrBlank()) {
                Text(
                    text = appearance.text.apply(summary, TextScope.Subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.45f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (widget != null) {
            widget()
        }
    }
}

@Composable
fun PrismSwitchPreference(
    title: String,
    summary: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    PrismBasePreference(
        title = title,
        summary = summary,
        icon = icon,
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
        widget = {
            PrismSwitchControl(
                checked = checked,
                onCheckedChange = onCheckedChange,
                titleForA11y = title,
                enabled = enabled
            )
        }
    )
}

@Composable
fun PrismClickablePreference(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    showChevron: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    PrismBasePreference(
        title = title,
        summary = summary,
        icon = icon,
        enabled = enabled,
        onClick = onClick,
        widget = if (showChevron) {
            {
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else null
    )
}

@Composable
fun PrismListPreference(
    title: String,
    options: List<Pair<String, String>>,
    value: String,
    onValueChange: (String) -> Unit,
    summary: String? = null,
    icon: ImageVector? = null,
    cancelText: String = "Cancel"
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == value }?.second ?: value

    PrismClickablePreference(
        title = title,
        summary = summary ?: selectedLabel,
        icon = icon,
        showChevron = true,
        onClick = { showDialog = true }
    )

    if (showDialog) {
        val appearance = LocalPrismAppearance.current
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = prismCardShape(),
            title = { Text(appearance.text.apply(title, TextScope.Heading)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { (optValue, optLabel) ->
                        val selected = optValue == value
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onValueChange(optValue)
                                    showDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onValueChange(optValue)
                                    showDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(cancelText)
                }
            }
        )
    }
}

@Composable
fun PrismBottomSheetDialog(
    onDismiss: () -> Unit,
    heightFraction: Float = 0.75f,
    content: @Composable () -> Unit
) {
    val appearance = LocalPrismAppearance.current
    val isAngular = LocalPrismRecipe.current.controls == ControlStyle.AngularFlat
    val topRadius = if (isAngular) 0.dp else (appearance.corner + 8).coerceAtLeast(24).dp

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(heightFraction)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = topRadius, topEnd = topRadius),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
                border = prismCardBorder(),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        content()
                    }
                }
            }
        }
    }
}

data class PrismAppEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val isSystem: Boolean,
    val userId: Int = 0,
    val isClone: Boolean = false
)

@Composable
fun rememberSandboxAppList(): State<List<PrismAppEntry>> {
    val context = LocalContext.current
    val state = remember { mutableStateOf<List<PrismAppEntry>>(emptyList()) }

    LaunchedEffect(context) {
        state.value = withContext(Dispatchers.IO) {
            loadAllProfileApps(context)
        }
    }
    return state
}

private fun loadAllProfileApps(context: Context): List<PrismAppEntry> {
    val pm = context.packageManager
    val launcherApps = context.getSystemService(LauncherApps::class.java)
    val userManager = context.getSystemService(UserManager::class.java)
    val currentUserId = UserHandle.myUserId()

    val userHandles = try {
        val profiles = userManager?.userProfiles ?: listOf(UserHandle.of(currentUserId))
        val distinct = LinkedHashMap<Int, UserHandle>()
        profiles.forEach { distinct[it.identifier] = it }
        if (!distinct.containsKey(currentUserId)) {
            distinct[currentUserId] = UserHandle.of(currentUserId)
        }
        distinct.values.toList()
    } catch (_: Exception) {
        listOf(UserHandle.of(currentUserId))
    }

    val results = ArrayList<PrismAppEntry>()
    val seenKeys = HashSet<String>()

    for (userHandle in userHandles) {
        val userId = userHandle.identifier
        val isClone = userId == 999 || (userId != currentUserId && try {
            userManager?.getUserInfo(userId)?.isCloneProfile == true
        } catch (_: Exception) { false })

        // Collect installed applications for this user (excluding RRO overlays)
        val installedApps = try {
            pm.getInstalledApplicationsAsUser(
                PackageManager.GET_META_DATA or PackageManager.MATCH_UNINSTALLED_PACKAGES,
                userId
            )
        } catch (_: Exception) {
            emptyList()
        }

        // Also capture launchable activities so cloned/hidden apps are never missed
        val launchablePkgs = HashSet<String>()
        try {
            launcherApps?.getActivityList(null, userHandle)?.forEach { info ->
                launchablePkgs.add(info.applicationInfo.packageName)
            }
        } catch (_: Exception) {
        }

        for (appInfo in installedApps) {
            val pkg = appInfo.packageName ?: continue
            if (pkg == context.packageName) continue
            if (isOverlayPackage(appInfo)) continue

            val key = "${pkg}_$userId"
            if (!seenKeys.add(key)) continue

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0

            // For secondary / clone users, only include launchable or user apps to avoid system clutter
            if (userId != currentUserId && isSystem && !launchablePkgs.contains(pkg)) {
                continue
            }

            val label = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                pkg
            }
            val baseIcon = try {
                pm.getApplicationIcon(appInfo)
            } catch (_: Exception) {
                pm.defaultActivityIcon
            }
            val icon = if (userId != currentUserId) {
                try {
                    pm.getUserBadgedIcon(baseIcon, userHandle)
                } catch (_: Exception) {
                    baseIcon
                }
            } else {
                baseIcon
            }

            results.add(
                PrismAppEntry(
                    packageName = pkg,
                    label = label,
                    icon = icon,
                    isSystem = isSystem,
                    userId = userId,
                    isClone = isClone
                )
            )
        }
    }

    return results.sortedBy { it.label.lowercase() }
}

private fun isOverlayPackage(appInfo: ApplicationInfo): Boolean {
    return try {
        val method = ApplicationInfo::class.java.getMethod("isResourceOverlay")
        (method.invoke(appInfo) as? Boolean) == true
    } catch (_: Exception) {
        appInfo.packageName.contains(".overlay") || appInfo.packageName.contains(".rro")
    }
}

fun observeSecureSetting(context: Context, key: String): Flow<Unit> = callbackFlow {
    val resolver = context.contentResolver
    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            trySend(Unit)
        }
    }
    try {
        resolver.registerContentObserver(
            Settings.Secure.getUriFor(key),
            false,
            observer
        )
    } catch (_: Exception) {
    }
    awaitClose {
        try {
            resolver.unregisterContentObserver(observer)
        } catch (_: Exception) {
        }
    }
}
