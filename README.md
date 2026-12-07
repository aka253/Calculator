# Android Calculator App

A feature-rich, modern Android calculator application built with Java, supporting standard arithmetic, scientific operations, memory functions, and calculation history.

## Features

- **Standard & Scientific Operations**: Addition, subtraction, multiplication, division, percentage, square root ($\sqrt{x}$), square ($x^2$), reciprocal ($1/x$), and sign toggling ($\pm$).
- **Memory Functions**: Memory Clear (MC), Memory Recall (MR), Memory Add (M+), Memory Subtract (M-), and Memory Store (MS).
- **Calculation History**: View past calculations with a slide-out history panel, clear history, and inspect previous expressions and results.
- **Robust Precision**: Uses `BigDecimal` for precise arithmetic calculations, preventing floating-point rounding errors.
- **State Preservation**: Fully preserves current input, expressions, memory state, and history across configuration changes (e.g., screen rotation).
- **Modern UI & Edge-to-Edge**: Implements Material Design guidelines with Edge-to-Edge window insets support, responsive layouts, and a clean dark/light-friendly interface.

## Tech Stack & Architecture

- **Language**: Java 11
- **Platform**: Android SDK (Min SDK 24, Target SDK 37)
- **UI Framework**: Android Views (`ConstraintLayout`, `LinearLayout`, `ListView`), Material Components, and Edge-to-Edge API (`androidx.activity.EdgeToEdge`)
- **Core Engine**: `CalculatorEngine` decoupled from UI for testability and clean separation of concerns
- **Testing**: JUnit unit tests (`CalculatorEngineTest`) and AndroidX Test instrumentation

## Project Structure

```text
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/calculator/
│   │   │   ├── CalculatorEngine.java    # Core calculation logic, memory, history, and state management
│   │   │   └── MainActivity.java        # UI controller, click listeners, and history panel management
│   │   ├── res/
│   │   │   ├── layout/                  # XML layouts (activity_main.xml, item_history.xml)
│   │   │   ├── drawable/                # Custom icons and backgrounds
│   │   │   └── values/                  # Strings, colors, styles, and themes
│   │   └── AndroidManifest.xml
│   ├── test/
│   │   └── java/com/example/calculator/
│   │       └── CalculatorEngineTest.java  # Unit tests for calculation engine
│   └── androidTest/
│       └── java/com/example/calculator/
│       │   └── ExampleInstrumentedTest.java
```

## Getting Started

### Prerequisites

- Android Studio (Koala or newer recommended)
- JDK 11 or higher
- Android SDK (Compile SDK 37, Min SDK 24)

### Building and Running

1. Clone or open the project in Android Studio.
2. Sync the project with Gradle files.
3. Select an emulator or connected physical Android device (API 24+).
4. Click **Run** (`Shift + F10`) to build and launch the app.

### Running Tests

To run unit tests via Gradle:
```bash
./gradlew testDebugUnitTest
```

To run instrumentation tests:
```bash
./gradlew connectedAndroidTest
```

## License

This project is open-source and available under the MIT License.
