package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.ui.components.Android17FrostedCanvasBackdrop
import com.example.ui.components.LocalLauncherBlurConfig
import com.example.ui.components.launcherFrostedGlass
import com.example.ui.theme.LocalM3ExpressiveConfig
import com.example.ui.theme.LocalOneUiConfig
import com.example.ui.theme.M3ExpressiveButtonGroup
import com.example.ui.theme.M3ExpressiveShapes
import com.example.ui.theme.M3ExpressiveSlider
import com.example.ui.theme.M3ExpressiveSwitch
import com.example.ui.theme.OneUiExpandableSettingsScaffold
import com.example.ui.theme.OneUiSeslSlider
import com.example.ui.theme.OneUiSeslSwitch
import com.example.ui.theme.OneUiSquircleShape
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SettingsBadgeColors
import com.example.ui.theme.m3ExpressivePress
import com.example.ui.theme.oneUiPressScale
import kotlin.math.roundToInt

@Composable
fun expressiveGroupItemShape(index: Int, count: Int): Shape {
    val oneUi = LocalOneUiConfig.current
    if (oneUi.sectionCards) {
        val r = oneUi.cardCornerDp
        return when {
            count <= 1 -> RoundedCornerShape(r)
            index == 0 -> RoundedCornerShape(topStart = r, topEnd = r, bottomStart = 0.dp, bottomEnd = 0.dp)
            index == count - 1 -> RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = r, bottomEnd = r)
            else -> RoundedCornerShape(0.dp)
        }
    }
    val outer = 24.dp
    val inner = 4.dp
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(
            topStart = outer,
            topEnd = outer,
            bottomStart = inner,
            bottomEnd = inner
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = inner,
            topEnd = inner,
            bottomStart = outer,
            bottomEnd = outer
        )
        else -> RoundedCornerShape(inner)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveSettingsScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backButtonTestTag: String = "settings_back_button",
    topBarAction: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    if (oneUi.expandableHeader) {
        OneUiExpandableSettingsScaffold(
            title = title,
            onBack = onBack,
            modifier = modifier,
            backButtonTestTag = backButtonTestTag,
            topBarAction = topBarAction,
            content = content
        )
        return
    }

    val m3e = LocalM3ExpressiveConfig.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )
    val surfaceBg = if (oneUi.sectionCards) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val collapsedFraction = scrollBehavior.state.collapsedFraction

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = surfaceBg,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        topBar = {
            LargeTopAppBar(
                title = {
                    val fontSize = lerp(34.sp, 22.sp, collapsedFraction)
                    val lineHeight = lerp(40.sp, 28.sp, collapsedFraction)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            letterSpacing = lerp((-0.4).sp, 0.sp, collapsedFraction)
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .m3ExpressivePress(enabled = m3e.spatialMotion, pressedScale = 0.88f)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                            .testTag(backButtonTestTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                },
                actions = {
                    if (topBarAction != null) {
                        Box(modifier = Modifier.padding(end = 8.dp)) {
                            topBarAction()
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceBg,
                    scrolledContainerColor = surfaceBg
                ),
                expandedHeight = 148.dp,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(),
                contentPadding = PaddingValues(
                    start = if (oneUi.sectionCards) 14.dp else 16.dp,
                    end = if (oneUi.sectionCards) 14.dp else 16.dp,
                    top = 4.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(if (oneUi.sectionCards) 0.dp else 2.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun ExpressiveSectionLabel(
    title: String,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiConfig.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = if (oneUi.sectionCards) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = if (oneUi.sectionCards) 13.sp else 14.sp
        ),
        color = if (oneUi.sectionCards) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.primary
        },
        modifier = modifier.padding(
            start = if (oneUi.sectionCards) 18.dp else 16.dp,
            top = if (oneUi.sectionCards) 20.dp else 22.dp,
            bottom = 10.dp
        )
    )
}

@Composable
fun ExpressiveSettingsRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    badgeColors: SettingsBadgeColors,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeShapeOverride: Shape? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val badgeShape = when {
        oneUi.sectionCards || oneUi.squircleIcons -> OneUiSquircleShape
        badgeShapeOverride != null -> badgeShapeOverride
        else -> CircleShape
    }
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    oneUi.animations -> Modifier.oneUiPressScale(enabled = true, motionScale = oneUi.motionScale, pressedScale = 0.985f)
                    m3e.spatialMotion -> Modifier.m3ExpressivePress(enabled = true, pressedScale = 0.975f)
                    else -> Modifier
                }
            )
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(badgeShape)
                        .background(badgeColors.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColors.iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (trailingContent != null) {
                    Spacer(Modifier.width(10.dp))
                    trailingContent()
                }
            }
            // Subtle Samsung One UI inset divider between stacked items inside a section card
            if (oneUi.sectionCards) {
                val isRoundedBottom = shape is RoundedCornerShape &&
                    shape.bottomStart != androidx.compose.foundation.shape.CornerSize(0.dp)
                if (!isRoundedBottom) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 76.dp, end = 18.dp),
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    val oneUi = LocalOneUiConfig.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = if (oneUi.sectionCards) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = if (oneUi.sectionCards) 13.sp else 14.sp
        ),
        color = if (oneUi.sectionCards) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.primary
        },
        modifier = Modifier.padding(
            start = if (oneUi.sectionCards) 18.dp else 16.dp,
            top = 22.dp,
            bottom = 10.dp
        )
    )
}

@Composable
fun SettingsCardGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    val cardShape = if (oneUi.sectionCards) oneUi.cardShape else RoundedCornerShape(24.dp)
    Surface(
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        border = if (oneUi.sectionCards) {
            androidx.compose.foundation.BorderStroke(
                width = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f)
            )
        } else null,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = if (oneUi.sectionCards) 10.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp), content = content)
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val badgeShape = if (oneUi.sectionCards || oneUi.squircleIcons) OneUiSquircleShape else CircleShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .then(
                when {
                    oneUi.animations -> Modifier.oneUiPressScale(enabled = true, motionScale = oneUi.motionScale, pressedScale = 0.985f)
                    m3e.spatialMotion -> Modifier.m3ExpressivePress(enabled = true, pressedScale = 0.985f)
                    else -> Modifier
                }
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(badgeShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        when {
            oneUi.controls -> OneUiSeslSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                motionScale = oneUi.motionScale
            )
            m3e.active -> M3ExpressiveSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
            else -> Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun SettingsSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                )
            }
        }
        when {
            oneUi.controls -> OneUiSeslSlider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange
            )
            m3e.active -> M3ExpressiveSlider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange
            )
            else -> Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps
            )
        }
    }
}

@Composable
fun <T> SettingsChipSelectorRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val oneUi = LocalOneUiConfig.current
    val m3e = LocalM3ExpressiveConfig.current
    val chipShape = if (oneUi.controls) CircleShape else RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 17.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(10.dp))
        if (m3e.active && !oneUi.controls && options.size in 2..5) {
            M3ExpressiveButtonGroup(
                options = options,
                selected = selected,
                onSelect = onSelect
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (value, label) ->
                    val isSelected = value == selected
                    Surface(
                        shape = chipShape,
                        color = if (isSelected) {
                            if (oneUi.controls) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .weight(1f)
                            .oneUiPressScale(enabled = oneUi.animations, motionScale = oneUi.motionScale)
                            .clip(chipShape)
                            .clickable { onSelect(value) }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) {
                                if (oneUi.controls) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

fun Float.toPercentLabel(): String = "${(this * 100f).roundToInt()}%"
