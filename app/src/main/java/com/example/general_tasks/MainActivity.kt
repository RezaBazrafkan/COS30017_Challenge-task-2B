package com.example.general_tasks

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.snackbar.Snackbar

class MainActivity : ComponentActivity() {

    private lateinit var placesGridLayout: GridLayout
    private lateinit var mainRootView: View

    // Keeps the location data in memory.
    private val locations = mutableListOf(
        LocationItem(
            name = "Brighton Beach",
            place = "Melbourne, Victoria, Australia",
            lastVisitDate = "12/03/2026",
            rating = 4.5f,
            imageResId = R.drawable.brighton_beach,
            isFavourite = true
        ),
        LocationItem(
            name = "Federation Square",
            place = "Melbourne, Victoria, Australia",
            lastVisitDate = "22/02/2026",
            rating = 4.0f,
            imageResId = R.drawable.federation_square,
            isFavourite = false
        ),
        LocationItem(
            name = "Royal Botanic Gardens",
            place = "Melbourne, Victoria, Australia",
            lastVisitDate = "05/01/2026",
            rating = 5.0f,
            imageResId = R.drawable.botanic_gardens,
            isFavourite = true
        ),
        LocationItem(
            name = "St Kilda Pier",
            place = "Melbourne, Victoria, Australia",
            lastVisitDate = "18/04/2026",
            rating = 4.0f,
            imageResId = R.drawable.st_kilda_pier,
            isFavourite = false
        )
    )

    // Receives the edited location from DetailActivity.
    private val editLocationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            handleReturnedLocation(result.data)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mainRootView = findViewById(R.id.mainRootView)
        placesGridLayout = findViewById(R.id.placesGridLayout)

        showLocationCards()

        // Handles edited data if MainActivity was opened again.
        handleReturnedLocation(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        // Handles edited data if MainActivity receives a new intent.
        handleReturnedLocation(intent)
    }

    // Adds all location cards to the grid.
    private fun showLocationCards() {
        placesGridLayout.removeAllViews()

        locations.forEachIndexed { index, location ->
            placesGridLayout.addView(createLocationCard(index, location))
        }
    }

    // Creates one card for one location.
    private fun createLocationCard(index: Int, location: LocationItem): LinearLayout {
        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(10, 10, 10, 10)
            setBackgroundResource(R.drawable.card_background)
            elevation = 3f

            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(8, 8, 8, 12)
            }
        }

        val imageView = ImageView(this).apply {
            setImageResource(location.imageResId)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = location.name

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                220
            )

            setOnClickListener {
                openDetailScreen(index, location)
            }
        }

        val nameTextView = TextView(this).apply {
            text = location.name
            gravity = Gravity.CENTER
            setTextAppearance(R.style.LocationNameStyle)
        }

        val ratingBar = RatingBar(this, null, android.R.attr.ratingBarStyleSmall).apply {
            rating = location.rating
            numStars = 5
            stepSize = 0.5f
            setIsIndicator(true)
            scaleX = 0.75f
            scaleY = 0.75f

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }

        cardLayout.addView(imageView)
        cardLayout.addView(nameTextView)
        cardLayout.addView(ratingBar)

        return cardLayout
    }

    // Opens the edit form for the selected location.
    private fun openDetailScreen(index: Int, location: LocationItem) {
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra(EXTRA_INDEX, index)
            putExtra(EXTRA_LOCATION, location)
        }

        editLocationLauncher.launch(intent)
    }

    // Updates the selected item after editing.
    private fun handleReturnedLocation(intent: Intent?) {
        val index = intent?.getIntExtra(EXTRA_INDEX, -1) ?: -1
        val updatedLocation = intent?.getParcelableExtra<LocationItem>(EXTRA_LOCATION)

        if (index in locations.indices && updatedLocation != null) {
            locations[index] = updatedLocation
            showLocationCards()

            Snackbar.make(
                mainRootView,
                getString(R.string.updated_message, updatedLocation.name),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    companion object {
        const val EXTRA_INDEX = "extra_index"
        const val EXTRA_LOCATION = "extra_location"
    }
}