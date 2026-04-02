# Quick Start

Fast, professional guide to run HealthyLifeTracker in under one minute.

## Project Location

C:\Users\Rafiq PC\Downloads\HealthyLifeTracker-App

## Option 1: One-Click Start (Recommended)

1. Open the project folder.
2. Double-click RUN_APP.bat.
3. The app will build if needed and launch automatically.

## Option 2: PowerShell Start

Run this command:

```powershell
cd "C:\Users\Rafiq PC\Downloads\HealthyLifeTracker-App"; if (!(Test-Path build)) { New-Item -ItemType Directory -Path build | Out-Null }; javac -d build HealthyLifeTrackerGUI.java; java -cp build HealthyLifeTrackerGUI
```

## First-Time Use

1. Enter your username on login.
2. Select a date.
3. Click Load Day.
4. Enter metrics and save each one.

## Main App Sections

- Dashboard: Daily score and progress overview
- Daily Entry: Input for water, calories, exercise, BMI
- History: Stored day-by-day records
- Summary: Trend insights and recommendations
- Profile and Goals: Personal profile and targets

## Generated Files (Expected)

- build/*.class during compilation
- health_users/<username>_data.jsonl when data is saved
- health_users/<username>_profile.cfg when profile/goals are saved
- health_users/<username>_report_yyyyMMdd_HHmmss.txt when exporting report

## Troubleshooting

1. Java not found: install JDK/JRE and ensure PATH is configured.
2. Build failed: run command from the project root folder.
3. App not opening: close old Java processes and run again.

## Support Files

- HealthyLifeTrackerGUI.java
- RUN_APP.bat
- health_users/
- README.md
