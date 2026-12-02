# NullBloat

**NullBloat** is a privacy-focused Android system monitor and non-root debloating utility engineered with Jetpack Compose, Material 3, and the Shizuku API. Styled around the **Nothing OS** monochrome and dot-matrix design language, it delivers real-time memory telemetry, process inspection, and safe user-level package management (`--user 0`) with zero risk of bricking your device.

---

## 📱 Screenshots

<p align="center">
  <img src="screenshots/monitor.png" width="31%" alt="Monitor — Live RAM & Running Processes" />
  <img src="screenshots/debloat.png" width="31%" alt="Debloat — Installed Packages & Safety Tiers" />
  <img src="screenshots/restorable.png" width="31%" alt="Restorable — Frozen & Removed Packages" />
</p>

---

## ✨ Features

* **⚡ Real-Time Hardware Telemetry:** Live RAM pool tracking, active/free capacity, foreground focus detection, and running process count (`dumpsys meminfo` / `dumpsys window`).
* **🧹 Safe Non-Root Debloating:** Uninstall OEM bloatware and background trackers for the current user profile (`pm uninstall -k --user 0`) via Shizuku.
* **❄️ Application Freezing:** Freeze (`pm disable-user`) and unfreeze background packages on demand to reclaim memory without removing APKs.
* **🔄 Instant One-Click Restoration:** Dedicated **Restorable** tab to restore removed or disabled system apps (`cmd package install-existing --user 0`).
* **🧠 Curated Safety Knowledge Base:** Built-in package classification (`Safe to Remove`, `Optional`, `User App`, `System Core`) with tap-to-expand package notes.
* **🎨 Nothing OS Design Language:** 3 theme modes (**Auto (System)**, **Light**, **Dark**) with a circular reveal transition, pure OLED black (`#000000`) & matte paper (`#F3F3F0`) palettes, Nothing Signal Red (`#D71921`) accents, dot-matrix RAM telemetry gauge, capsule controls, tabular monospace readouts, and a 7×7 dot-matrix `Ø` adaptive & monochrome launcher icon.
* **🌀 Responsive Motion & Telemetry UX:** Scroll-collapsible RAM widget with sticky search and filter chips, pull-to-refresh across all tabs, pulsing ghost skeleton loading states, and directional tab transitions.

---

## 🏗️ Architecture

```
dev.monu.nullbloat
├── MainActivity.kt                # Edge-to-edge host & Shizuku binder/permission listeners
├── data
│   ├── CuratedKnowledgeBase.kt    # Package safety ratings & descriptions
│   ├── ShizukuManager.kt          # Shizuku binder lifecycle & privileged shell execution
│   └── SystemMonitorRepository.kt # System memory telemetry & package inspection
├── model
│   └── AppInfo.kt                 # Immutable domain models (AppInfo, SafetyLevel, SystemHealth)
├── ui
│   ├── components
│   │   ├── AppIcon.kt             # Asynchronous LRU-cached application icon loader
│   │   ├── AppItemCard.kt         # Package card with expandable notes & capsule actions
│   │   ├── GhostLoading.kt        # Pulsing Nothing OS skeleton cards for initial load
│   │   ├── NothingPrimitives.kt   # Dot-matrix gauge, dotted dividers, and status LEDs
│   │   └── SystemHealthCard.kt    # Live dot-matrix memory telemetry widget
│   ├── screens
│   │   └── MainScreen.kt          # Dashboard (Monitor, Debloat, Restorable) & pull-to-refresh
│   └── theme
│       ├── Color.kt               # Nothing OS dark/light color tokens
│       └── Theme.kt               # NullBloatTheme & system bar icon sync
└── viewmodel
    └── MainViewModel.kt           # State management & reactive coroutine pipelines
```

---

## 📋 Prerequisites

1. Android 8.0 (Oreo / API 26) or higher.
2. [Shizuku](https://shizuku.rikka.app/) installed and running on your Android device (via Wireless Debugging, ADB, or Root).
3. Grant **NullBloat** permission when prompted by Shizuku.

---

## 🛠️ Build and Installation

### Prerequisites
* JDK 17+
* Android SDK (API 34)

### Clone & Build
```bash
# Clone the repository
git clone https://github.com/MonuChaudhary14/NullBloat.git
cd NullBloat

# Run unit tests
./gradlew testDebugUnitTest

# Build & install debug APK
./gradlew installDebug

# Build & install R8-minified release APK
./gradlew installRelease
```

---

## 🔒 Safety & Reversibility

NullBloat operates strictly via user-level package management (`--user 0`):
* System core APKs remain intact in the system partition.
* Removed applications can be restored at any time directly within the app's **Restorable** tab or via ADB:
  ```bash
  adb shell cmd package install-existing --user 0 <package.name>
  ```
