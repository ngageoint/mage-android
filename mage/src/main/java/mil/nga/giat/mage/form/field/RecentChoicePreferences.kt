package mil.nga.giat.mage.form.field

import android.content.Context
import androidx.preference.PreferenceManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Tracks the most recently chosen values for a select/multi-select form field
 */
class RecentChoicePreferences(context: Context, formId: Long, name: String) {

  companion object {
    private const val MAX_RECENT_CHOICES = 3
    private const val PREFERENCE_KEY_TEMPLATE = "RECENT_CHOICES_FORM_%d_FIELD_%s"

    private val gson = Gson()
    private val listType = object : TypeToken<List<String>>() {}.type
  }

  private val preferences = PreferenceManager.getDefaultSharedPreferences(context)
  private val key = PREFERENCE_KEY_TEMPLATE.format(formId, name)

  fun getRecentChoices(): List<String> {
    val json = preferences.getString(key, null) ?: return emptyList()
    return try {
      gson.fromJson<List<String>>(json, listType) ?: emptyList()
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun addRecentChoices(values: List<String>) {
    if (values.isEmpty()) return

    val recent = getRecentChoices().toMutableList()
    values.forEach { value ->
      recent.remove(value)
      recent.add(0, value)
    }

    preferences.edit()
      .putString(key, gson.toJson(recent.take(MAX_RECENT_CHOICES)))
      .apply()
  }
}
