package com.alexandria.chalk

import java.net.URLEncoder

// Demo neighborhood pins, never represented as verified business addresses.
enum class AustinArea(val lat: Double, val lon: Double, val landmark: String) {
    DOWNTOWN(30.2658, -97.7519, "Austin Central Library"),
    SOUTH(30.2465, -97.7505, "South Congress Ave & W Mary St"),
    EAST(30.2623, -97.7274, "Plaza Saltillo Station"),
    WEST(30.2670, -97.7730, "Zilker Metropolitan Park"),
    NORTH(30.3070, -97.7260, "Shipe Park");

    // Projection of the bundled 2024 TIGER/Line Travis County roads and area water.
    val x get() = (0.5 + (lon + 97.748) * 30000 / 3600).toFloat()
    val y get() = (0.5 - (lat - 30.277) * 34700 / 4200).toFloat()
    val directionsUrl get() = "https://www.google.com/maps/dir/?api=1&destination=" +
        URLEncoder.encode("$landmark, Austin, TX", "UTF-8")
}
