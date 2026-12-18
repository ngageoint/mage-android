package mil.nga.giat.mage.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mil.nga.giat.mage.R
import mil.nga.giat.mage.ui.theme.MageTheme3
import mil.nga.giat.mage.ui.theme.onSurfaceEmphasis

/**
 * Filtering for observations via map or observation list
 */

@Composable
fun ObservationFilterScreen(
   onNavigateUp: () -> Unit,
   onUserFilterClick: () -> Unit,
   viewModel: ObservationFilterViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()

   ObservationFilterScreenContent(
      uiState = uiState,
      onNavigateUp = onNavigateUp,
      onUserFilterClick = onUserFilterClick,
      onFavoritesChanged = viewModel::setFavoritesEnabled,
      onImportantChanged = viewModel::setImportantEnabled,
      onTimeFilterSelected = viewModel::setTimeFilter,
      onCustomTimeNumberChanged = viewModel::setCustomTimeNumber,
      onCustomTimeUnitSelected = viewModel::setCustomTimeUnit
   )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObservationFilterScreenContent(
   uiState: ObservationFilterUiState,
   onNavigateUp: () -> Unit,
   onUserFilterClick: () -> Unit,
   onFavoritesChanged: (Boolean) -> Unit,
   onImportantChanged: (Boolean) -> Unit,
   onTimeFilterSelected: (Int) -> Unit,
   onCustomTimeNumberChanged: (Int) -> Unit,
   onCustomTimeUnitSelected: (String) -> Unit
) {
   MageTheme3 {
      Scaffold(
         containerColor = Color.White,
         topBar = {
            TopAppBar(
               title = { Text(stringResource(R.string.observation_filter)) },
               navigationIcon = {
                  IconButton(onClick = onNavigateUp) {
                     Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                  }
               },
               colors = TopAppBarDefaults.topAppBarColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  titleContentColor = Color.White
               ),
               modifier = Modifier
                  .background(MaterialTheme.colorScheme.primary)
                  .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            )
         }
      ) { paddingValues ->
         Column(modifier = Modifier.padding(paddingValues)) {
            CheckableFilterRow(
               title = stringResource(R.string.favorites),
               description = stringResource(R.string.show_favorite_observations),
               checked = uiState.favoritesEnabled,
               onCheckedChange = onFavoritesChanged
            )

            HorizontalDivider()

            CheckableFilterRow(
               title = stringResource(R.string.important),
               description = stringResource(R.string.show_important_observations),
               checked = uiState.importantEnabled,
               onCheckedChange = onImportantChanged
            )

            HorizontalDivider()

            UserFilterRow(
               preview = uiState.filteredUsersPreview,
               onClick = onUserFilterClick
            )

            HorizontalDivider()

            Text(
               text = stringResource(R.string.time_filter),
               style = MaterialTheme.typography.labelLarge,
               color = MaterialTheme.colorScheme.onSurfaceEmphasis,
               modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
            )

            TimeFilterRow(
               title = stringResource(R.string.all),
               description = stringResource(R.string.all_observation_description),
               filterId = 0,
               selectedFilterId = uiState.timeFilterId,
               onSelected = onTimeFilterSelected
            )

            TimeFilterRow(
               title = stringResource(R.string.today),
               description = stringResource(R.string.today_observation_description),
               filterId = integerResource(R.integer.time_filter_today),
               selectedFilterId = uiState.timeFilterId,
               onSelected = onTimeFilterSelected
            )

            TimeFilterRow(
               title = stringResource(R.string.twenty_four_hours),
               description = stringResource(R.string.twenty_four_hours_observation_description),
               filterId = integerResource(R.integer.time_filter_last_24_hours),
               selectedFilterId = uiState.timeFilterId,
               onSelected = onTimeFilterSelected
            )

            TimeFilterRow(
               title = stringResource(R.string.last_week),
               description = stringResource(R.string.last_week_observation_description),
               filterId = integerResource(R.integer.time_filter_last_week),
               selectedFilterId = uiState.timeFilterId,
               onSelected = onTimeFilterSelected
            )

            TimeFilterRow(
               title = stringResource(R.string.last_month),
               description = stringResource(R.string.last_month_observation_description),
               filterId = integerResource(R.integer.time_filter_last_month),
               selectedFilterId = uiState.timeFilterId,
               onSelected = onTimeFilterSelected
            )

            TimeFilterRow(
               title = stringResource(R.string.custom),
               description = stringResource(R.string.custom_observation_description),
               filterId = integerResource(R.integer.time_filter_custom),
               selectedFilterId = uiState.timeFilterId,
               onSelected = onTimeFilterSelected
            )

            if (uiState.timeFilterId == integerResource(R.integer.time_filter_custom)) {
               CustomTimeWindowRow(
                  customTimeNumber = uiState.customTimeNumber,
                  customTimeUnit = uiState.customTimeUnit,
                  onCustomTimeNumberChanged = onCustomTimeNumberChanged,
                  onCustomTimeUnitSelected = onCustomTimeUnitSelected
               )
            }
         }
      }
   }
}

@Composable
private fun CheckableFilterRow(
   title: String,
   description: String,
   checked: Boolean,
   onCheckedChange: (Boolean) -> Unit
) {
   Row(
      modifier = Modifier
         .fillMaxWidth()
         .clickable { onCheckedChange(!checked) }
         .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
   ) {
      Checkbox(checked = checked, onCheckedChange = onCheckedChange)

      Column(modifier = Modifier.padding(start = 16.dp)) {
         Text(text = title, style = MaterialTheme.typography.bodyLarge)
         Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceEmphasis
         )
      }
   }
}

@Composable
private fun UserFilterRow(
   preview: String,
   onClick: () -> Unit
) {
   Row(
      modifier = Modifier
         .fillMaxWidth()
         .clickable(onClick = onClick)
         .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
   ) {
      Text(
         text = stringResource(R.string.user_filter),
         style = MaterialTheme.typography.bodyLarge,
         modifier = Modifier.padding(end = 8.dp)
      )

      Text(
         text = preview,
         style = MaterialTheme.typography.bodyMedium,
         color = MaterialTheme.colorScheme.onSurfaceEmphasis,
         maxLines = 1,
         modifier = Modifier.weight(1f)
      )

      Icon(
         Icons.AutoMirrored.Filled.ArrowForwardIos,
         contentDescription = null,
         modifier = Modifier.padding(start = 8.dp)
      )
   }
}

@Composable
private fun TimeFilterRow(
   title: String,
   description: String,
   filterId: Int,
   selectedFilterId: Int,
   onSelected: (Int) -> Unit
) {
   val selected = filterId == selectedFilterId

   Row(
      modifier = Modifier
         .fillMaxWidth()
         .selectable(selected = selected, onClick = { onSelected(filterId) })
         .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
   ) {
      RadioButton(selected = selected, onClick = { onSelected(filterId) })

      Column(modifier = Modifier.padding(start = 16.dp)) {
         Text(text = title, style = MaterialTheme.typography.bodyLarge)
         Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceEmphasis
         )
      }
   }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomTimeWindowRow(
   customTimeNumber: Int,
   customTimeUnit: String,
   onCustomTimeNumberChanged: (Int) -> Unit,
   onCustomTimeUnitSelected: (String) -> Unit
) {
   val timeUnitEntries = stringArrayResource(R.array.timeUnitEntries)
   var expanded by remember { mutableStateOf(false) }
   var numberText by remember(customTimeNumber) { mutableStateOf(customTimeNumber.toString()) }

   Row(
      modifier = Modifier
         .fillMaxWidth()
         .padding(start = 48.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
      verticalAlignment = Alignment.CenterVertically
   ) {
      Text(
         text = stringResource(R.string.last),
         style = MaterialTheme.typography.bodyLarge,
         modifier = Modifier.padding(end = 8.dp)
      )

      TextField(
         value = numberText,
         onValueChange = { value ->
            numberText = value
            value.toIntOrNull()?.let { onCustomTimeNumberChanged(it) }
         },
         modifier = Modifier.weight(1f)
      )

      ExposedDropdownMenuBox(
         expanded = expanded,
         onExpandedChange = { expanded = it },
         modifier = Modifier.padding(start = 8.dp)
      ) {
         OutlinedTextField(
            value = customTimeUnit,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
         )

         ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
         ) {
            timeUnitEntries.forEach { unit ->
               DropdownMenuItem(
                  text = { Text(unit) },
                  onClick = {
                     onCustomTimeUnitSelected(unit)
                     expanded = false
                  }
               )
            }
         }
      }
   }
}

@Preview
@Composable
private fun ObservationFilterScreenPreview() {
   ObservationFilterScreenContent(
      uiState = ObservationFilterUiState(
         timeFilterId = 4,
         favoritesEnabled = true,
         filteredUsersPreview = "John Doe, Jane Smith"
      ),
      onNavigateUp = {},
      onUserFilterClick = {},
      onFavoritesChanged = {},
      onImportantChanged = {},
      onTimeFilterSelected = {},
      onCustomTimeNumberChanged = {},
      onCustomTimeUnitSelected = {}
   )
}
