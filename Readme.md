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
app/src/main/
├── java/com/jalsanchay/tracker/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── RainfallEntry.kt       ← Room @Entity
│   │   ├── RainfallDao.kt         ← Room @Dao (queries)
│   │   └── AppDatabase.kt         ← Room @Database (singleton)
│   ├── viewmodel/
│   │   └── MainViewModel.kt       ← All calculations + LiveData
│   └── ui/
│       ├── setup/SetupFragment.kt
│       ├── dashboard/DashboardFragment.kt
│       ├── entry/DataEntryFragment.kt
│       ├── report/MonthlyReportFragment.kt
│       └── tips/TipsFragment.kt
└── res/
    ├── layout/                    ← XML screen designs
    ├── navigation/nav_graph.xml   ← Screen flow
    ├── menu/bottom_nav_menu.xml
    ├── drawable/                  ← Water tank progress, icons
    └── values/                    ← Colors, strings, themes


Setup Instructions

1. Clone or download the project
2. Open in Android Studio
3. Let Gradle sync complete
4. Run on an emulator (API 26+) or physical device
5. On first launch, enter your roof area, tank capacity, and roof material — then start logging!
