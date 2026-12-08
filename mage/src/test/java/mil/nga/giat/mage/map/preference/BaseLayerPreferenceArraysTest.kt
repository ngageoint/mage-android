package mil.nga.giat.mage.map.preference

import com.google.android.gms.maps.GoogleMap
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * `baseLayerEntries`/`baseLayerValues` in arrays.xml back the Base Layer preference and feed
 * GoogleMap.mapType directly (see MapFragment). The arrays are matched up by list position, so a
 * misordering silently swaps which base layer gets applied (e.g. "Hybrid" applying
 * MAP_TYPE_SATELLITE) without any compiler or resource-linking error to catch it.
 */
class BaseLayerPreferenceArraysTest {

   @Test
   fun `baseLayerValues match the Google Maps type each baseLayerEntries label names`() {
      val arraysXml = File("src/main/res/values/arrays.xml")
      val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(arraysXml)

      val entries = readStringArray(document, "baseLayerEntries")
      val values = readStringArray(document, "baseLayerValues").map { it.toInt() }

      val expected = mapOf(
         "Standard" to GoogleMap.MAP_TYPE_NORMAL,
         "Satellite" to GoogleMap.MAP_TYPE_SATELLITE,
         "Hybrid" to GoogleMap.MAP_TYPE_HYBRID,
         "Terrain" to GoogleMap.MAP_TYPE_TERRAIN
      )

      assertEquals(expected.keys.toList(), entries)
      entries.forEachIndexed { index, label ->
         assertEquals("value for \"$label\"", expected[label], values[index])
      }
   }

   private fun readStringArray(document: org.w3c.dom.Document, arrayName: String): List<String> {
      val arrays = document.getElementsByTagName("string-array")
      for (i in 0 until arrays.length) {
         val array = arrays.item(i)
         val name = array.attributes.getNamedItem("name")?.nodeValue
         if (name == arrayName) {
            val items = (array as org.w3c.dom.Element).getElementsByTagName("item")
            return (0 until items.length).map { items.item(it).textContent }
         }
      }
      throw AssertionError("string-array \"$arrayName\" not found")
   }
}
