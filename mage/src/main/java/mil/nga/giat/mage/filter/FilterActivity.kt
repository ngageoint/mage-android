package mil.nga.giat.mage.filter

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FilterActivity : AppCompatActivity() {
   private val viewModel: FilterViewModel by viewModels()

   override fun onCreate(savedInstanceState: Bundle?) {
      super.onCreate(savedInstanceState)

      setContent {
         FilterScreen(
            onNavigateUp = { finish() },
            onObservationFilterClick = { startActivity(Intent(this, ObservationFilterActivity::class.java)) },
            onLocationFilterClick = { startActivity(Intent(this, LocationFilterActivity::class.java)) },
            viewModel = viewModel
         )
      }
   }

   override fun onResume() {
      super.onResume()
      viewModel.refresh()
   }
}
