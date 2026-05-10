package com.example.general_tasks

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback


class DetailActivity : ComponentActivity() {

    private lateinit var detailImageView: ImageView
    private lateinit var nameEditText: EditText
    private lateinit var placeEditText: EditText
    private lateinit var dateEditText: EditText
    private lateinit var detailRatingBar: RatingBar
    private lateinit var favouriteCheckBox: CheckBox
    private lateinit var backButton: Button

    private var locationIndex: Int = -1
    private var currentLocation: LocationItem? = null
    private var isClosing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        connectViews()
        readIntentData()
        setupBackActions()
    }

    // Connects layout views to Kotlin variables.
    private fun connectViews() {
        detailImageView = findViewById(R.id.detailImageView)
        nameEditText = findViewById(R.id.nameEditText)
        placeEditText = findViewById(R.id.placeEditText)
        dateEditText = findViewById(R.id.dateEditText)
        detailRatingBar = findViewById(R.id.detailRatingBar)
        favouriteCheckBox = findViewById(R.id.favouriteCheckBox)
        backButton = findViewById(R.id.backButton)
    }

    // Reads the selected location sent from MainActivity.
    private fun readIntentData() {
        locationIndex = intent.getIntExtra(EXTRA_INDEX, -1)

        currentLocation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_LOCATION, LocationItem::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_LOCATION)
        }

        currentLocation?.let { location ->
            fillForm(location)
        }
    }

    // Fills the form with the current location values.
    private fun fillForm(location: LocationItem) {
        detailImageView.setImageResource(location.imageResId)
        detailImageView.contentDescription = location.name

        nameEditText.setText(location.name)
        placeEditText.setText(location.place)
        dateEditText.setText(location.lastVisitDate)

        detailRatingBar.rating = location.rating
        favouriteCheckBox.isChecked = location.isFavourite
    }

    // Sets the same save behavior for the button and device back.
    private fun setupBackActions() {
        backButton.setOnClickListener {
            saveChangesAndReturn()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveChangesAndReturn()
            }
        })
    }

    // Saves valid changes and returns them to MainActivity.
    private fun saveChangesAndReturn() {
        if (isClosing) {
            return
        }

        val oldLocation = currentLocation

        if (oldLocation == null || locationIndex < 0) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        val name = nameEditText.text.toString().trim()
        val place = placeEditText.text.toString().trim()
        val date = dateEditText.text.toString().trim()

        if (!LocationValidator.hasRequiredText(name, place, date)) {
            Toast.makeText(this, R.string.required_error, Toast.LENGTH_SHORT).show()
            return
        }

        if (!LocationValidator.isValidDate(date)) {
            Toast.makeText(this, R.string.date_error, Toast.LENGTH_SHORT).show()
            return
        }

        val updatedLocation = oldLocation.copy(
            name = name,
            place = place,
            lastVisitDate = date,
            rating = detailRatingBar.rating,
            isFavourite = favouriteCheckBox.isChecked
        )

        val resultIntent = Intent().apply {
            putExtra(EXTRA_INDEX, locationIndex)
            putExtra(EXTRA_LOCATION, updatedLocation)
        }

        isClosing = true
        setResult(RESULT_OK, resultIntent)

        if (isTaskRoot) {
            val mainIntent = Intent(this, MainActivity::class.java).apply {
                putExtra(EXTRA_INDEX, locationIndex)
                putExtra(EXTRA_LOCATION, updatedLocation)
            }

            startActivity(mainIntent)
        }

        finish()
    }

    companion object {
        const val EXTRA_INDEX = MainActivity.EXTRA_INDEX
        const val EXTRA_LOCATION = MainActivity.EXTRA_LOCATION
    }
}