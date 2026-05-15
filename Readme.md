🌊Jal-Sanchay Tracker
Turn rainfall into data. Make conservation measurable.
Jal-Sanchay (meaning Water Wealth in Hindi) is an Android application that helps Indian households track the effectiveness of their rooftop rainwater
harvesting systems. By entering roof area and daily rainfall, the app calculates exactly how many litres have been harvested and translates that into household days saved.

🛠️ Technologies Used
Android Studio
Kotlin
Jetpack Compose
SharedPreferences
Material Design Components

The Formula
Litres Harvested = Roof Area (sq ft) × Rainfall (mm) × 0.0929 × Runoff Coefficient
Roof MaterialRunoff CoefficientConcrete / Tile0.90Metal / GI Sheet0.85Clay Tile0.75Thatched Roof0.60
Impact Score:
Household Days = Total Litres ÷ (4 persons × 135 L/day)
135 L/day is the Bureau of Indian Standards (BIS) per-capita domestic water benchmark.


**Project Structure**

<img width="612" height="713" alt="image" src="https://github.com/user-attachments/assets/fdcee8fd-bc98-4c83-bb9f-add7808384c4" />


Setup Instructions

1. Clone or download the project
2. Open in Android Studio
3. Let Gradle sync complete
4. Run on an emulator (API 26+) or physical device
5. On first launch, enter your roof area, tank capacity, and roof material — then start logging!
