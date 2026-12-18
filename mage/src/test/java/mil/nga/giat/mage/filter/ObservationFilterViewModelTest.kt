package mil.nga.giat.mage.filter

import android.app.Application
import android.content.SharedPreferences
import android.content.res.Resources
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit4.MockKRule
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import io.mockk.Runs
import mil.nga.giat.mage.R
import mil.nga.giat.mage.utils.UserFilterPrefsManager
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ObservationFilterViewModelTest {

    @get:Rule
    val mockkRule = MockKRule(this)

    @MockK private lateinit var mockApplication: Application
    @MockK private lateinit var mockResources: Resources
    @MockK private lateinit var mockPreferences: SharedPreferences
    @MockK private lateinit var mockUserFilterPrefsManager: UserFilterPrefsManager

    private val mockEditor: SharedPreferences.Editor = mockk(relaxed = true)

    private lateinit var viewModel: ObservationFilterViewModel

    private val activeTimeFilterKey = "activeTimeFilter"
    private val customTimeNumberKey = "customObservationTimeNumberFilter"
    private val customTimeUnitKey = "customObservationTimeUnitFilter"
    private val activeFavoritesFilterKey = "activeFavoritesFilter"
    private val activeImportantFilterKey = "activeImportantFilter"
    private val timeUnitEntries = arrayOf("Hours", "Days", "Months")

    @Before
    fun setUp() {
        every { mockApplication.getString(R.string.activeTimeFilterKey) } returns activeTimeFilterKey
        every { mockApplication.getString(R.string.customObservationTimeNumberFilterKey) } returns customTimeNumberKey
        every { mockApplication.getString(R.string.customObservationTimeUnitFilterKey) } returns customTimeUnitKey
        every { mockApplication.getString(R.string.activeFavoritesFilterKey) } returns activeFavoritesFilterKey
        every { mockApplication.getString(R.string.activeImportantFilterKey) } returns activeImportantFilterKey
        every { mockApplication.resources } returns mockResources
        every { mockResources.getInteger(R.integer.time_filter_last_month) } returns 4
        every { mockResources.getStringArray(R.array.timeUnitEntries) } returns timeUnitEntries

        //by default, simulate an empty preferences store: always fall back to the provided default
        every { mockPreferences.getInt(any(), any()) } answers { secondArg() }
        every { mockPreferences.getBoolean(any(), any()) } answers { secondArg() }
        every { mockPreferences.getString(any(), any()) } answers { secondArg() }
        every { mockPreferences.edit() } returns mockEditor
        every { mockEditor.apply() } just Runs
        every { mockUserFilterPrefsManager.getUserFilterDisplayNames() } returns ""
    }

    private fun initializeViewModel() {
        viewModel = ObservationFilterViewModel(
            application = mockApplication,
            preferences = mockPreferences,
            userFilterPrefsManager = mockUserFilterPrefsManager
        )
    }

    @Test
    fun `init - defaults to last month, no custom window, and no action filters when preferences are empty`() {
        initializeViewModel()

        val uiState = viewModel.uiState.value
        assertEquals(4, uiState.timeFilterId)
        assertEquals(0, uiState.customTimeNumber)
        assertEquals("Hours", uiState.customTimeUnit)
        assertEquals(false, uiState.favoritesEnabled)
        assertEquals(false, uiState.importantEnabled)
        assertEquals("", uiState.filteredUsersPreview)
    }

    @Test
    fun `init - loads previously stored filter values from preferences`() {
        every { mockPreferences.getInt(activeTimeFilterKey, any()) } returns 5
        every { mockPreferences.getInt(customTimeNumberKey, any()) } returns 3
        every { mockPreferences.getString(customTimeUnitKey, any()) } returns "Days"
        every { mockPreferences.getBoolean(activeFavoritesFilterKey, any()) } returns true
        every { mockPreferences.getBoolean(activeImportantFilterKey, any()) } returns true
        every { mockUserFilterPrefsManager.getUserFilterDisplayNames() } returns "Alice, Bob"

        initializeViewModel()

        val uiState = viewModel.uiState.value
        assertEquals(5, uiState.timeFilterId)
        assertEquals(3, uiState.customTimeNumber)
        assertEquals("Days", uiState.customTimeUnit)
        assertEquals(true, uiState.favoritesEnabled)
        assertEquals(true, uiState.importantEnabled)
        assertEquals("Alice, Bob", uiState.filteredUsersPreview)
    }

    @Test
    fun `refreshUsersPreview - re-reads the filtered users preview from UserFilterPrefsManager`() {
        initializeViewModel()
        assertEquals("", viewModel.uiState.value.filteredUsersPreview)

        every { mockUserFilterPrefsManager.getUserFilterDisplayNames() } returns "Charlie"
        viewModel.refreshUsersPreview()

        assertEquals("Charlie", viewModel.uiState.value.filteredUsersPreview)
    }

    @Test
    fun `setTimeFilter - updates state and persists to preferences`() {
        initializeViewModel()

        viewModel.setTimeFilter(5)

        assertEquals(5, viewModel.uiState.value.timeFilterId)
        verify { mockEditor.putInt(activeTimeFilterKey, 5) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `setCustomTimeNumber - updates state and persists to preferences`() {
        initializeViewModel()

        viewModel.setCustomTimeNumber(7)

        assertEquals(7, viewModel.uiState.value.customTimeNumber)
        verify { mockEditor.putInt(customTimeNumberKey, 7) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `setCustomTimeUnit - updates state and persists to preferences`() {
        initializeViewModel()

        viewModel.setCustomTimeUnit("Months")

        assertEquals("Months", viewModel.uiState.value.customTimeUnit)
        verify { mockEditor.putString(customTimeUnitKey, "Months") }
        verify { mockEditor.apply() }
    }

    @Test
    fun `setFavoritesEnabled - updates state and persists to preferences`() {
        initializeViewModel()

        viewModel.setFavoritesEnabled(true)

        assertEquals(true, viewModel.uiState.value.favoritesEnabled)
        verify { mockEditor.putBoolean(activeFavoritesFilterKey, true) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `setImportantEnabled - updates state and persists to preferences`() {
        initializeViewModel()

        viewModel.setImportantEnabled(true)

        assertEquals(true, viewModel.uiState.value.importantEnabled)
        verify { mockEditor.putBoolean(activeImportantFilterKey, true) }
        verify { mockEditor.apply() }
    }
}
