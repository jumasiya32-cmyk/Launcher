package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MathEvaluator
import com.example.data.UiStrings
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.model.LauncherSettings
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianGlassElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AppDrawerSheet(
  visible: Boolean,
  apps: List<InstalledApp>,
  settings: LauncherSettings,
  searchQuery: String,
  selectedCategory: AppCategory,
  showHidden: Boolean,
  strings: UiStrings,
  onSearchChange: (String) -> Unit,
  onCategoryChange: (AppCategory) -> Unit,
  onToggleShowHidden: () -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
  onSearchWeb: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
  ) {
    BackHandler(enabled = visible) { onDismiss() }

    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val filteredApps = remember(apps, searchQuery, selectedCategory, showHidden, settings.hiddenPackages) {
      apps.filter { app ->
        val hiddenOk = showHidden || app.packageName !in settings.hiddenPackages
        val catOk = selectedCategory == AppCategory.ALL || app.category == selectedCategory
        val queryOk = searchQuery.isBlank() ||
          app.label.contains(searchQuery, ignoreCase = true) ||
          app.packageName.contains(searchQuery, ignoreCase = true)
        hiddenOk && catOk && queryOk
      }
    }

    val mathResult = remember(searchQuery) { MathEvaluator.evaluateIfMath(searchQuery) }
    val letters = remember(filteredApps) {
      filteredApps.mapNotNull { it.label.firstOrNull()?.uppercaseChar() }.distinct()
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianBlack.copy(alpha = 0.94f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(top = 10.dp),
      ) {
        // Top Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = strings.allAppsTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
            )
            Text(
              text = "${filteredApps.size} ${strings.appsCountSuffix}",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (settings.hiddenPackages.isNotEmpty()) {
              FilterChip(
                selected = showHidden,
                onClick = onToggleShowHidden,
                label = { Text(strings.showHiddenToggle) },
                leadingIcon = {
                  Icon(
                    imageVector = if (showHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(ObsidianSurfaceVariant)
                .testTag("drawer_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = TextPrimary,
              )
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        // Search Field
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchChange,
          singleLine = true,
          placeholder = {
            Text(
              text = strings.searchHint,
              color = TextSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = strings.cdSearchLabel(),
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Clear",
                  tint = TextSecondary,
                )
              }
            }
          },
          shape = RoundedCornerShape(22.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = ObsidianGlassElevated,
            unfocusedContainerColor = ObsidianGlassElevated,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = ObsidianOutline,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("drawer_search_input"),
        )

        // Inline Math Result Banner
        if (mathResult != null) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = "${strings.mathResultPrefix}: $mathResult",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
              )
            }
          }
        }

        // Category Filter Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AppCategory.entries.forEach { category ->
            val selected = category == selectedCategory
            FilterChip(
              selected = selected,
              onClick = { onCategoryChange(category) },
              label = { Text(strings.categoryLabel(category)) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier.testTag("category_chip_${category.name}"),
            )
          }
        }

        // Grid + A-Z Rail
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          if (filteredApps.isEmpty()) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
              modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            ) {
              Text(
                text = strings.noAppsFound,
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary,
              )
              if (searchQuery.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.clickable { onSearchWeb(searchQuery) },
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Public,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = "${strings.searchWebFallback} \"$searchQuery\"",
                      style = MaterialTheme.typography.labelLarge,
                      color = TextPrimary,
                    )
                  }
                }
              }
            }
          } else {
            LazyVerticalGrid(
              state = gridState,
              columns = GridCells.Fixed(settings.gridColumns),
              contentPadding = PaddingValues(start = 16.dp, end = 34.dp, top = 4.dp, bottom = 24.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              items(
                items = filteredApps,
                key = { "${it.packageName}/${it.activityName}" },
              ) { app ->
                AppIconTile(
                  app = app,
                  shapeStyle = settings.iconShape,
                  showLabel = settings.showIconLabels,
                  isPinnedBadge = app.packageName in settings.pinnedPackages,
                  onClick = {
                    onAppClick(app)
                    onDismiss()
                  },
                  onLongClick = { onAppLongClick(app) },
                )
              }
            }

            // A-Z Fast Index Rail
            if (letters.size > 4 && searchQuery.isBlank()) {
              Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .align(Alignment.CenterEnd)
                  .fillMaxHeight()
                  .padding(end = 6.dp, top = 8.dp, bottom = 16.dp)
                  .width(22.dp)
                  .clip(CircleShape)
                  .background(ObsidianGlassElevated.copy(alpha = 0.65f))
                  .padding(vertical = 6.dp),
              ) {
                letters.take(18).forEach { letter ->
                  Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                      .clickable {
                        val idx = filteredApps.indexOfFirst {
                          it.label.firstOrNull()?.uppercaseChar() == letter
                        }
                        if (idx >= 0) {
                          scope.launch { gridState.animateScrollToItem(idx) }
                        }
                      }
                      .padding(vertical = 1.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun UiStrings.cdSearchLabel(): String = "Search"
