package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val state: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false,
    val isUserAdded: Boolean = false
) {
    companion object {
        val PRESETS = listOf(
            SavedLocationEntity("new_delhi", "New Delhi", "Delhi NCR", 28.6139, 77.2090, true, false),
            SavedLocationEntity("mumbai", "Mumbai", "Maharashtra", 19.0760, 72.8777, false, false),
            SavedLocationEntity("bengaluru", "Bengaluru", "Karnataka", 12.9716, 77.5946, false, false),
            SavedLocationEntity("kolkata", "Kolkata", "West Bengal", 22.5726, 88.3639, false, false),
            SavedLocationEntity("chennai", "Chennai", "Tamil Nadu", 13.0827, 80.2707, false, false),
            SavedLocationEntity("hyderabad", "Hyderabad", "Telangana", 17.3850, 78.4867, false, false),
            SavedLocationEntity("srinagar", "Srinagar", "Jammu & Kashmir", 34.0837, 74.7973, false, false),
            SavedLocationEntity("leh", "Leh Ladakh", "Ladakh UT", 34.1526, 77.5771, false, false),
            SavedLocationEntity("guwahati", "Guwahati", "Assam / Northeast", 26.1158, 91.7086, false, false),
            SavedLocationEntity("goa", "Panaji (Goa)", "Goa", 15.4909, 73.8278, false, false),
            SavedLocationEntity("jaipur", "Jaipur", "Rajasthan", 26.9124, 75.7873, false, false),
            SavedLocationEntity("kochi", "Kochi", "Kerala", 9.9312, 76.2673, false, false),
            SavedLocationEntity("shimla", "Shimla", "Himachal Pradesh", 31.1048, 77.1734, false, false)
        )
    }
}
