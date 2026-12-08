package mil.nga.giat.mage.data.repository.map

import android.app.Application
import android.content.SharedPreferences
import com.google.android.gms.maps.GoogleMap
import com.google.maps.android.compose.MapType
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import mil.nga.giat.mage.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class MapRepositoryTest {

   @get:Rule
   val mockkRule = MockKRule(this)

   @MockK private lateinit var mockApplication: Application
   @MockK(relaxUnitFun = true) private lateinit var mockPreferences: SharedPreferences

   private lateinit var repository: MapRepository

   @Before
   fun setUp() {
      every { mockApplication.getString(R.string.baseLayerKey) } returns "baseLayerKey"
      repository = MapRepository(mockApplication, mockPreferences)
   }

   @Test
   fun `maps MAP_TYPE_NORMAL to MapType NORMAL`() = runTest {
      every { mockPreferences.getInt("baseLayerKey", GoogleMap.MAP_TYPE_NORMAL) } returns GoogleMap.MAP_TYPE_NORMAL
      assertEquals(MapType.NORMAL, repository.baseMapType.first())
   }

   @Test
   fun `maps MAP_TYPE_SATELLITE to MapType SATELLITE`() = runTest {
      every { mockPreferences.getInt("baseLayerKey", GoogleMap.MAP_TYPE_NORMAL) } returns GoogleMap.MAP_TYPE_SATELLITE
      assertEquals(MapType.SATELLITE, repository.baseMapType.first())
   }

   @Test
   fun `maps MAP_TYPE_TERRAIN to MapType TERRAIN`() = runTest {
      every { mockPreferences.getInt("baseLayerKey", GoogleMap.MAP_TYPE_NORMAL) } returns GoogleMap.MAP_TYPE_TERRAIN
      assertEquals(MapType.TERRAIN, repository.baseMapType.first())
   }

   @Test
   fun `maps MAP_TYPE_HYBRID to MapType HYBRID`() = runTest {
      every { mockPreferences.getInt("baseLayerKey", GoogleMap.MAP_TYPE_NORMAL) } returns GoogleMap.MAP_TYPE_HYBRID
      assertEquals(MapType.HYBRID, repository.baseMapType.first())
   }

   @Test
   fun `maps an unrecognized value to MapType NONE`() = runTest {
      every { mockPreferences.getInt("baseLayerKey", GoogleMap.MAP_TYPE_NORMAL) } returns -1
      assertEquals(MapType.NONE, repository.baseMapType.first())
   }
}
