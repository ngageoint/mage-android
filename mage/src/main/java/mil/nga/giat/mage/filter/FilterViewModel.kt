package mil.nga.giat.mage.filter

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import mil.nga.giat.mage.R
import org.apache.commons.lang3.StringUtils
import javax.inject.Inject

data class FilterUiState(
   val observationFilterDescription: String = "",
   val locationFilterDescription: String = ""
)

@HiltViewModel
class FilterViewModel @Inject constructor(
   private val application: Application,
   private val preferences: SharedPreferences
) : ViewModel() {

   private val _uiState = MutableStateFlow(FilterUiState())
   val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

   fun refresh() {
      _uiState.value = FilterUiState(
         observationFilterDescription = observationFilterDescription(),
         locationFilterDescription = locationFilterDescription()
      )
   }

   private fun observationFilterDescription(): String {
      val filters = mutableListOf<String>()

      val filterId = getTimeFilterId()
      when (filterId) {
         application.resources.getInteger(R.integer.time_filter_last_month) -> filters.add("Last Month")
         application.resources.getInteger(R.integer.time_filter_last_week) -> filters.add("Last Week")
         application.resources.getInteger(R.integer.time_filter_last_24_hours) -> filters.add("Last 24 Hours")
         application.resources.getInteger(R.integer.time_filter_today) -> filters.add("Since Midnight")
         application.resources.getInteger(R.integer.time_filter_custom) -> {
            val timeNumber = preferences.getInt(application.getString(R.string.customObservationTimeNumberFilterKey), 0)
            val timeUnit = preferences.getString(
               application.getString(R.string.customObservationTimeUnitFilterKey),
               application.resources.getStringArray(R.array.timeUnitEntries)[0]
            )
            filters.add("Last $timeNumber $timeUnit")
         }
      }

      val actionFilters = mutableListOf<String>()
      if (preferences.getBoolean(application.getString(R.string.activeFavoritesFilterKey), false)) {
         actionFilters.add("Favorites")
      }
      if (preferences.getBoolean(application.getString(R.string.activeImportantFilterKey), false)) {
         actionFilters.add("Important")
      }
      if (actionFilters.isNotEmpty()) {
         filters.add(StringUtils.join(actionFilters, " & "))
      }

      val filter = StringUtils.join(filters, ", ")
      return filter.ifEmpty { "All" }
   }

   private fun locationFilterDescription(): String {
      return when (getLocationTimeFilterId()) {
         application.resources.getInteger(R.integer.time_filter_last_month) -> "Last Month"
         application.resources.getInteger(R.integer.time_filter_last_week) -> "Last Week"
         application.resources.getInteger(R.integer.time_filter_last_24_hours) -> "Last 24 Hours"
         application.resources.getInteger(R.integer.time_filter_today) -> "Since Midnight"
         application.resources.getInteger(R.integer.time_filter_custom) -> {
            val timeNumber = preferences.getInt(application.getString(R.string.customLocationTimeNumberFilterKey), 0)
            val timeUnit = preferences.getString(
               application.getString(R.string.customLocationTimeUnitFilterKey),
               application.resources.getStringArray(R.array.timeUnitEntries)[0]
            )
            "Last $timeNumber $timeUnit"
         }
         else -> "All"
      }
   }

   private fun getTimeFilterId(): Int {
      return preferences.getInt(
         application.getString(R.string.activeTimeFilterKey),
         application.resources.getInteger(R.integer.time_filter_last_month)
      )
   }

   private fun getLocationTimeFilterId(): Int {
      return preferences.getInt(
         application.getString(R.string.activeLocationTimeFilterKey),
         application.resources.getInteger(R.integer.time_filter_last_month)
      )
   }
}
