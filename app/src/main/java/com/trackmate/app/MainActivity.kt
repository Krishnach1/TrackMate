
package com.trackmate.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.ScaleBarOverlay
import org.osmdroid.tileprovider.tilesource.TileSourceFactory

class MainActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private lateinit var status: TextView

    companion object {
        private const val LOCATION_REQUEST_CODE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "📍 TrackMate"
            textSize = 26f
            setTextColor(Color.rgb(20, 80, 60))
            gravity = Gravity.CENTER
            setPadding(12, 22, 12, 22)
        }

        status = TextView(this).apply {
            text = "Your Live Location"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(10, 12, 10, 12)
        }

        map = MapView(this).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(true)

            controller.setZoom(5.0)
            controller.setCenter(GeoPoint(22.5, 82.0))

            overlays.add(ScaleBarOverlay(this@MainActivity))
        }

        val locateButton = Button(this).apply {
            text = "📍 My Current Location"

            setOnClickListener {
                checkLocationPermission()
            }
        }

        layout.addView(title)
        layout.addView(status)

        layout.addView(
            map,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        layout.addView(locateButton)

        setContentView(layout)
    }

    private fun checkLocationPermission() {

        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {

            status.text = "GPS Permission Granted"

        } else {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == LOCATION_REQUEST_CODE) {

            val granted = grantResults.any {
                it == PackageManager.PERMISSION_GRANTED
            }

            status.text = if (granted) {
                "GPS Permission Granted"
            } else {
                "Location Permission Denied"
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (::map.isInitialized) {
            map.onResume()
        }
    }

    override fun onPause() {

        if (::map.isInitialized) {
            map.onPause()
        }

        super.onPause()
    }

    override fun onDestroy() {
        if (::map.isInitialized) {
            map.onDetach()
        }

        super.onDestroy()
    }
}
