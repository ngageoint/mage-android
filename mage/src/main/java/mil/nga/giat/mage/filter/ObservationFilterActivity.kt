package mil.nga.giat.mage.filter

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Filter based on observation properties
 */

@AndroidEntryPoint
class ObservationFilterActivity : AppCompatActivity() {
   private val viewModel: ObservationFilterViewModel by viewModels()

   override fun onCreate(savedInstanceState: Bundle?) {
      super.onCreate(savedInstanceState)

      setContent {
         ObservationFilterScreen(
            onNavigateUp = { finish() },
            onUserFilterClick = { startActivity(Intent(this, ObservationUserFilterActivity::class.java)) },
            viewModel = viewModel
         )
      }
   }

   override fun onResume() {
      super.onResume()
      viewModel.refreshUsersPreview()
   }
}
