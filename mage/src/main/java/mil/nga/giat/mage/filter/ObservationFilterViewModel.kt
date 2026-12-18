package mil.nga.giat.mage.filter

import android.app.Application
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import mil.nga.giat.mage.R
import mil.nga.giat.mage.utils.UserFilterPrefsManager
import javax.inject.Inject

data class ObservationFilterUiState(
   val timeFilterId: Int = 0,
   val customTimeNumber: Int = 0,
   val customTimeUnit: String = "",
   val favoritesEnabled: Boolean = false,
   val importantEnabled: Boolean = false,
   val filteredUsersPreview: String = ""
)

@HiltViewModel
class ObservationFilterViewModel @Inject constructor(
   private val application: Application,
   private val preferences: SharedPreferences,
   private val userFilterPrefsManager: UserFilterPrefsManager
) : ViewModel() {

   private val _uiState = MutableStateFlow(
      ObservationFilterUiState(
         timeFilterId = preferences.getInt(
            application.getString(R.string.activeTimeFilterKey),
            application.resources.getInteger(R.integer.time_filter_last_month)
         ),
         customTimeNumber = preferences.getInt(application.getString(R.string.customObservationTimeNumberFilterKey), 0),
         customTimeUnit = preferences.getString(
            application.getString(R.string.customObservationTimeUnitFilterKey),
            application.resources.getStringArray(R.array.timeUnitEntries)[0]
         ) ?: application.resources.getStringArray(R.array.timeUnitEntries)[0],
         favoritesEnabled = preferences.getBoolean(application.getString(R.string.activeFavoritesFilterKey), false),
         importantEnabled = preferences.getBoolean(application.getString(R.string.activeImportantFilterKey), false),
         filteredUsersPreview = userFilterPrefsManager.getUserFilterDisplayNames()
      )
   )
   val uiState: StateFlow<ObservationFilterUiState> = _uiState.asStateFlow()

   fun refreshUsersPreview() {
      _uiState.update { it.copy(filteredUsersPreview = userFilterPrefsManager.getUserFilterDisplayNames()) }
   }

   fun setTimeFilter(timeFilterId: Int) {
      _uiState.update { it.copy(timeFilterId = timeFilterId) }
      preferences.edit { putInt(application.getString(R.string.activeTimeFilterKey), timeFilterId) }
   }

   fun setCustomTimeNumber(number: Int) {
      _uiState.update { it.copy(customTimeNumber = number) }
      preferences.edit { putInt(application.getString(R.string.customObservationTimeNumberFilterKey), number) }
   }

   fun setCustomTimeUnit(unit: String) {
      _uiState.update { it.copy(customTimeUnit = unit) }
      preferences.edit { putString(application.getString(R.string.customObservationTimeUnitFilterKey), unit) }
   }

   fun setFavoritesEnabled(enabled: Boolean) {
      _uiState.update { it.copy(favoritesEnabled = enabled) }
      preferences.edit { putBoolean(application.getString(R.string.activeFavoritesFilterKey), enabled) }
   }

   fun setImportantEnabled(enabled: Boolean) {
      _uiState.update { it.copy(importantEnabled = enabled) }
      preferences.edit { putBoolean(application.getString(R.string.activeImportantFilterKey), enabled) }
   }
}
