# HealthyLifeTracker

[![Java](https://img.shields.io/badge/Java-17%2B-007396?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com)
[![Platform](https://img.shields.io/badge/Platform-Windows-0078D6?style=for-the-badge&logo=windows&logoColor=white)](#quick-run)
[![UI](https://img.shields.io/badge/UI-Java%20Swing-2E8B57?style=for-the-badge)](#application-sections)
[![Status](https://img.shields.io/badge/Status-Active-2EA043?style=for-the-badge)](#healthylifetracker)
[![Docs](https://img.shields.io/badge/Docs-Updated-1F6FEB?style=for-the-badge)](#current-project-layout)
[![License](https://img.shields.io/badge/License-Private-lightgrey?style=for-the-badge)](#healthylifetracker)

Professional Java Swing desktop app for daily health monitoring, built with a clean file structure and simple one-click execution.

---

## Why This Project

HealthyLifeTracker helps users maintain consistent daily health habits by tracking:
- Water intake
- Calorie intake
- Exercise time and activity type
- BMI (from height and weight)

The app also provides history, trend summary, personal goals, and per-user data separation.

---

## Current Project Layout

| Path | Purpose | Required |
| --- | --- | --- |
| HealthyLifeTrackerGUI.java | Main application source code | Yes |
| RUN_APP.bat | One-click launcher for Windows | Yes |
| health_users/ | User data and profile storage | Yes |
| QUICKSTART.md | Polished quick-start guide | Recommended |
| QUICKSTART.txt | Fast operational guide | Recommended |
| README.md | Full project documentation | Recommended |
| backups/ | Backup ZIP snapshots | Optional |

---

## Quick Run

### Option A: One-click (Recommended)
1. Open the project folder.
2. Double-click RUN_APP.bat.
3. App starts automatically.

### Option B: PowerShell

```powershell
cd "C:\Users\Rafiq PC\Downloads\HealthyLifeTracker-App"
if (!(Test-Path build)) { New-Item -ItemType Directory -Path build | Out-Null }
javac -d build HealthyLifeTrackerGUI.java
java -cp build HealthyLifeTrackerGUI
```

---

## Runtime Behavior and File Generation

### Files that are generated normally
- build/*.class during compilation
- health_users/<username>_data.jsonl when user data is saved
- health_users/<username>_profile.cfg when profile/goals are saved
- health_users/<username>_report_yyyyMMdd_HHmmss.txt when exporting report

### File creation improvements already applied
- Root-level class files are avoided by running from build/
- Empty user data files are not created if there is no data to save

---

## User Workflow

1. Start app and enter a username.
2. Select a date and click Load Day.
3. Save metrics for water, calories, exercise, and BMI.
4. Review dashboard and summary trends.
5. Export report when needed.

---

## Application Sections

- Dashboard: Daily metrics, score, and progress indicators
- Daily Entry: Input panel for core health metrics
- History: Saved day-by-day records
- Summary: Trend insights and recommendations
- Profile and Goals: Baseline profile and target management

---

## Troubleshooting

### Java not found
Install Java (JDK/JRE) and ensure it is available in PATH.

### Compilation error
Run commands from the project root and verify HealthyLifeTrackerGUI.java is present.

### App does not open
Close existing Java windows/processes and run RUN_APP.bat again.

---

## Maintenance Notes

- You can safely delete build/ anytime; it will be recreated on next run.
- Keep backups/ for recovery points before major changes.
- Main production run path is intentionally minimal and clean.