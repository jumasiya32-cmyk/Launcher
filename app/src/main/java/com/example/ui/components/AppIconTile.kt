package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.model.IconShapeStyle
import com.example.model.InstalledApp
import com.example.ui.theme.ObsidianGlassElevated
import com.example.ui.theme.TextPrimary

fun iconClipShape(style: IconShapeStyle): Shape = when (style) {
  IconShapeStyle.SQUIRCLE -> RoundedCornerShape(18.dp)
  IconShapeStyle.CIRCLE -> CircleShape
  IconShapeStyle.ROUNDED -> RoundedCornerShape(12.dp)
  IconShapeStyle.TEARDROP -> RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomStart = 24.dp,
    bottomEnd = 6.dp,
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
  app: InstalledApp,
  shapeStyle: IconShapeStyle,
  showLabel: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconSize: Dp = 54.dp,
  isPinnedBadge: Boolean = false,
) {
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1f,
    animationSpec = spring(stiffness = 600f),
    label = "icon_press_scale",
  )

  val clipShape = remember(shapeStyle) { iconClipShape(shapeStyle) }
  val iconBitmap = remember(app.packageName, app.activityName, app.icon) {
    runCatching {
      app.icon?.toBitmap(width = 144, height = 144)?.asImageBitmap()
    }.getOrNull()
  }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .scale(scale)
      .clip(RoundedCornerShape(16.dp))
      .combinedClickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
        onLongClick = {
          haptics.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
      )
      .padding(vertical = 6.dp, horizontal = 4.dp)
      .testTag("app_tile_${app.packageName}"),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(iconSize)
        .clip(clipShape)
        .background(ObsidianGlassElevated)
        .border(
          width = 0.75.dp,
          color = Color.White.copy(alpha = 0.14f),
          shape = clipShape,
        ),
    ) {
      if (iconBitmap != null) {
        Image(
          bitmap = iconBitmap,
          contentDescription = app.label,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        Icon(
          imageVector = Icons.Rounded.Apps,
          contentDescription = app.label,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(28.dp),
        )
      }

      if (isPinnedBadge) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(5.dp)
            .size(7.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        )
      }
    }

    if (showLabel) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelMedium,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.widthIn(max = 76.dp),
      )
    }
  }
}
