# Dow Jones Live Tracker

A real-time desktop application that streams live Dow Jones Industrial Average (DJIA) prices and renders them as a continuously updating line chart.

---

## Overview

The app polls the Yahoo Finance API every **5 seconds**, stores the last **20 data points** in a sliding window queue, and pushes chart updates onto the JavaFX Application Thread — giving you a clean, always-current view of DJIA price movement without any browser overhead.

---

## Features

- Live DJIA price feed via Yahoo Finance (`^DJI`)
- Auto-refreshing line chart — no manual reload needed
- Sliding window of the last 20 data points to keep the chart readable
- Dark-themed UI with custom CSS styling
- Graceful shutdown: background executor is cleanly stopped when the window closes

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| UI Framework | JavaFX 21 |
| Build Tool | Gradle 9.4.1 |
| Data Source | Yahoo Finance API (HTTP/JSON) |
| Testing | JUnit Jupiter 5 |

---

## Prerequisites

- **Java 21** (JDK) — [Download](https://adoptium.net/)
- **Gradle** is bundled via the Gradle Wrapper (`./gradlew`) — no separate install needed

---

## Getting Started

```bash
# Clone the repository
git clone https://github.com/Anunay666/DowJonesApp.git
cd DowJonesApp

# Build and run
./gradlew run
```

The application window will open immediately and begin fetching live data.

---

## Project Structure

```
DowJonesApp/
├── app/
│   ├── build.gradle                        # App-level Gradle config
│   └── src/main/
│       ├── java/org/example/App.java       # Main application entry point
│       └── resources/style.css             # Custom dark-theme stylesheet
├── gradle/
│   └── wrapper/                            # Gradle wrapper files
├── settings.gradle
└── gradle.properties
```

---

## How It Works

1. A `ScheduledExecutorService` fires every 5 seconds on a background thread.
2. Each tick calls `fetchDJIAPrice()`, which hits the Yahoo Finance v8 chart endpoint and parses `regularMarketPrice` from the JSON response.
3. The result is wrapped in a `StockRecord` (timestamp + price) and pushed into a `LinkedList`-backed queue capped at 20 entries.
4. `Platform.runLater()` marshals the chart update back onto the JavaFX Application Thread, keeping UI rendering thread-safe.

---

## License

This project is open source and available under the [MIT License](LICENSE).
