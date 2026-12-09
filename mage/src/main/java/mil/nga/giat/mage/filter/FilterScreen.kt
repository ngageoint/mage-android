package mil.nga.giat.mage.filter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import mil.nga.giat.mage.R
import mil.nga.giat.mage.ui.theme.MageTheme3

@Composable
fun FilterScreen(
   onNavigateUp: () -> Unit,
   onObservationFilterClick: () -> Unit,
   onLocationFilterClick: () -> Unit,
   viewModel: FilterViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()

   FilterScreenContent(
      uiState = uiState,
      onNavigateUp = onNavigateUp,
      onObservationFilterClick = onObservationFilterClick,
      onLocationFilterClick = onLocationFilterClick
   )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterScreenContent(
   uiState: FilterUiState,
   onNavigateUp: () -> Unit,
   onObservationFilterClick: () -> Unit,
   onLocationFilterClick: () -> Unit
) {
   MageTheme3 {
      Scaffold(
         topBar = {
            TopAppBar(
               title = { Text(stringResource(R.string.filter)) },
               navigationIcon = {
                  IconButton(onClick = onNavigateUp) {
                     Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                  }
               },
               modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            )
         }
      ) { paddingValues ->
         Column(modifier = Modifier.padding(paddingValues)) {
            FilterRow(
               title = stringResource(R.string.observation_filter),
               description = uiState.observationFilterDescription,
               onClick = onObservationFilterClick
            )

            HorizontalDivider()

            FilterRow(
               title = stringResource(R.string.locations_filter),
               description = uiState.locationFilterDescription,
               onClick = onLocationFilterClick
            )
         }
      }
   }
}

@Composable
private fun FilterRow(
   title: String,
   description: String,
   onClick: () -> Unit
) {
   Column(
      modifier = Modifier
         .fillMaxWidth()
         .clickable(onClick = onClick)
         .padding(16.dp)
   ) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
         text = description,
         style = MaterialTheme.typography.bodyMedium,
         color = MaterialTheme.colorScheme.onSurfaceVariant,
         modifier = Modifier.padding(top = 4.dp)
      )
   }
}
