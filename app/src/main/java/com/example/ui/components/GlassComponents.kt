package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassFillBase
import com.example.ui.theme.GlassFillDark
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftPurple

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                // Top-right soft purple ambient orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            DeepViolet.copy(alpha = 0.22f),
                            SoftPurple.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.maxDimension * 0.55f
                )
                // Bottom-left cool graphite sheen
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LavenderGlow.copy(alpha = 0.12f),
                            DeepSpace.copy(alpha = 0.4f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.88f),
                        radius = size.maxDimension * 0.50f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.88f),
                    radius = size.maxDimension * 0.50f
                )
            },
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    highlighted: Boolean = false,
    darkBackdrop: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassCardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (highlighted) SoftPurple.copy(alpha = 0.72f) else GlassBorderBright,
        label = "glassBorderColor"
    )

    val fillBrush = if (darkBackdrop) {
        Brush.linearGradient(
            colors = listOf(
                GlassFillDark,
                Color(0xCC0D0D14)
            )
        )
    } else if (highlighted) {
        Brush.linearGradient(
            colors = listOf(
                SoftPurple.copy(alpha = 0.22f),
                GlassFillElevated,
                DeepViolet.copy(alpha = 0.12f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                GlassFillElevated,
                GlassFillBase,
                Color(0x09FFFFFF)
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            borderColor,
            if (highlighted) GlassBorderPurple else GlassBorderSubtle,
            borderColor.copy(alpha = 0.35f)
        )
    )

    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(fillBrush)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .let { mod ->
            if (onClick != null) {
                mod.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = SoftPurple),
                    onClick = onClick
                )
            } else mod
        }
        .padding(contentPadding)

    Box(modifier = baseModifier, content = content)
}

@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "primaryBtnScale"
    )

    val containerBrush = if (enabled) {
        Brush.linearGradient(
            colors = listOf(LavenderGlow, SoftPurple, DeepViolet)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0x33FFFFFF), Color(0x22FFFFFF))
        )
    }

    Box(
        modifier = modifier
            .let { if (testTag != null) it.testTag(testTag) else it }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .height(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(containerBrush)
            .border(
                width = 1.dp,
                color = PureWhite.copy(alpha = if (enabled) 0.45f else 0.12f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = ObsidianBlack),
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) ObsidianBlack else SilverMuted,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) ObsidianBlack else SilverMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = PureWhite,
    testTag: String? = null
) {
    LiquidGlassCard(
        modifier = modifier
            .let { if (testTag != null) it.testTag(testTag) else it }
            .minimumInteractiveComponentSize()
            .height(48.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    tint: Color = if (selected) SoftPurple else PureWhite,
    size: Dp = 48.dp,
    testTag: String? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .let { if (testTag != null) it.testTag(testTag) else it }
            .size(size)
            .minimumInteractiveComponentSize(),
        shape = CircleShape,
        color = if (selected) SoftPurple.copy(alpha = 0.22f) else GlassFillDark,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) SoftPurple.copy(alpha = 0.75f) else GlassBorderBright
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
fun GlassTopBar(
    title: String,
    subtitle: String? = null,
    navigationIcon: ImageVector? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (navigationIcon != null && onNavigationClick != null) {
            GlassIconButton(
                icon = navigationIcon,
                contentDescription = "Back",
                onClick = onNavigationClick,
                testTag = "top_bar_back_button"
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions
        )
    }
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .let { if (testTag != null) it.testTag(testTag) else it }
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SoftPurple.copy(alpha = 0.24f) else GlassFillBase,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) SoftPurple.copy(alpha = 0.7f) else GlassBorderSubtle
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) LavenderGlow else SilverMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else SilverMuted,
                maxLines = 1
            )
        }
    }
}
