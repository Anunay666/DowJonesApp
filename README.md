<div align="center">

# 📈 Dow Jones Live Tracker

**A real-time desktop application streaming live DJIA prices with a continuously updating line chart.**

![Java](https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?style=for-the-badge&logo=java&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.4.1-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Active-brightgreen?style=for-the-badge)

</div>

---

## What It Does

The app connects to the **Yahoo Finance API** every **5 seconds**, maintains a **sliding window of the last 20 price points**, and renders them as a live-updating line chart — all inside a sleek dark-themed desktop window built with JavaFX.

No browser. No refresh button. Just live market data.

---

## Features

- **Live DJIA feed** — polls Yahoo Finance's `^DJI` endpoint every 5 seconds
- **Sliding window queue** — always displays the most recent 20 data points for a clean, focused view
- **Thread-safe UI updates** — background executor and `Platform.runLater()` keep the JavaFX thread clean
- **Dark-themed interface** — custom CSS styling for a modern look
- **Graceful shutdown** — executor service is cleanly terminated on window close

---

## Tech Stack

| | Technology | Purpose |
|---|---|---|
| **Language** | Java 21 | Core application logic |
| **UI** | JavaFX 21 | Desktop GUI & charting |
| **Build** | Gradle 9.4.1 (Wrapper) | Dependency management & build |
| **Data Source** | Yahoo Finance API | Live DJIA price feed |
| **Concurrency** | `ScheduledExecutorService` | Background polling thread |
| **Testing** | JUnit Jupiter 5 | Unit test framework |

---

## Getting Started

### Prerequisites

- **Java 21 JDK** — [Download from Adoptium](https://adoptium.net/)
- No other installs needed — Gradle is bundled via the wrapper

### Run Locally

```bash
# 1. Clone the repository
git clone https://github.com/Anunay666/DowJonesApp.git
cd DowJonesApp

# 2. Build and launch
./gradlew run
```

The application window opens immediately and starts streaming live data.

---

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    JavaFX UI Thread                      │
│                                                         │
│   LineChart  ◄──── Platform.runLater() ◄──────────┐    │
└─────────────────────────────────────────────────────────┘
                                                     │
┌─────────────────────────────────────────────────────────┐
│             ScheduledExecutorService (5s interval)       │
│                                                         │
│   fetchDJIAPrice()  ──►  StockRecord  ──►  Queue[20]  ──┘
│        │
│   Yahoo Finance API (HTTP GET → JSON parse)             │
└─────────────────────────────────────────────────────────┘
```

1. A background thread fires every **5 seconds**
2. `fetchDJIAPrice()` hits the Yahoo Finance v8 endpoint and extracts `regularMarketPrice`
3. The result is wrapped in a `StockRecord` (timestamp + price) and added to a capped queue
4. `Platform.runLater()` safely pushes the updated data series onto the JavaFX Application Thread

---

## Project Structure

```
DowJonesApp/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── java/org/example/
│       │   └── App.java              # Application entry point + all core logic
│       └── resources/
│           └── style.css             # Dark-theme stylesheet
├── gradle/wrapper/                   # Bundled Gradle wrapper
├── settings.gradle
└── gradle.properties
```

---

## License

This project is open source and available under the [MIT License](LICENSE).

---

<div align="center">

Built by [Anunay Dingari](https://github.com/Anunay666)

</div>
