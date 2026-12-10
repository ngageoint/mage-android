package mil.nga.giat.mage.cache

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Environment
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit4.MockKRule
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import mil.nga.giat.mage.map.cache.CacheProvider
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File

/**
 * copyToCache() derives its destination file name from untrusted input (a content provider's
 * DISPLAY_NAME, or a path handed in by the caller). A crafted name containing "../" segments
 * must not be able to make the destination file land outside the cache directory.
 */
class CacheUtilsTest {

   @get:Rule
   val mockkRule = MockKRule(this)

   @get:Rule
   val tempFolder = TemporaryFolder()

   @MockK private lateinit var context: Context
   @MockK(relaxUnitFun = true) private lateinit var cacheProvider: CacheProvider
   @MockK private lateinit var contentResolver: ContentResolver
   @MockK private lateinit var uri: Uri

   private lateinit var filesDir: File
   private lateinit var cacheDirectory: File
   private lateinit var cacheUtils: CacheUtils

   @Before
   fun setUp() {
      filesDir = tempFolder.newFolder("files")
      cacheDirectory = File(filesDir, "caches")

      mockkStatic(Environment::class)
      every { Environment.getExternalStorageState() } returns Environment.MEDIA_REMOVED

      every { context.filesDir } returns filesDir
      every { context.contentResolver } returns contentResolver
      every { contentResolver.openInputStream(uri) } answers { ByteArrayInputStream(ByteArray(0)) }
      every { cacheProvider.removeCacheOverlay(any()) } returns false

      cacheUtils = CacheUtils(context, cacheProvider)
   }

   @After
   fun tearDown() {
      unmockkStatic(Environment::class)
   }

   @Test
   fun `strips path traversal segments and keeps the file inside the cache directory`() = runTest {
      cacheUtils.copyToCache(uri, "../../../../evil.gpkg")

      assertTrue(File(cacheDirectory, "evil.gpkg").exists())
      assertFalse(File(filesDir, "evil.gpkg").exists())
   }

   @Test
   fun `strips an absolute path and keeps the file inside the cache directory`() = runTest {
      val outsideDirectory = tempFolder.newFolder("outside")
      val maliciousPath = File(outsideDirectory, "evil.gpkg").absolutePath

      cacheUtils.copyToCache(uri, maliciousPath)

      assertTrue(File(cacheDirectory, "evil.gpkg").exists())
      assertFalse(File(outsideDirectory, "evil.gpkg").exists())
   }

   @Test
   fun `writes a normal file name into the cache directory`() = runTest {
      cacheUtils.copyToCache(uri, "map.gpkg")

      assertTrue(File(cacheDirectory, "map.gpkg").exists())
   }
}
