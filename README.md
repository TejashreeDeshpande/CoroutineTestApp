# CoroutineTestApp 🚀

A comprehensive Android POC (Proof of Concept) application designed to demonstrate and explain Kotlin Coroutines and Flows for developers of all levels. Built with **Jetpack Compose** and **Material 3**.

## 📱 Project Overview

This app serves as a living documentation for Kotlin Coroutines. It categorizes 21 different concepts into interactive examples where you can see the behavior in real-time and read detailed technical explanations.

## 🛠️ Key Concepts Explained

### 1. Basic Coroutines
*   **Launch**: Fires a "fire-and-forget" coroutine. Use it for tasks that don't return a result.
*   **Async/Await**: Used for tasks that return a result. `await()` suspends until the value is ready.
*   **Delay**: Non-blocking sleep. It suspends the coroutine without blocking the underlying thread.
*   **Job & Join**: Managing coroutine lifecycles. `join()` waits for a coroutine to complete.

### 2. Intermediate & Error Handling
*   **Dispatchers**: Control which thread the coroutine runs on (`Main`, `IO`, `Default`).
*   **Exception Handling**: Using `try-catch` and `CoroutineExceptionHandler` to prevent app crashes.
*   **Timeout**: Automatically cancelling a coroutine if it takes too long.
*   **SupervisorScope**: Ensures that a failure in one child coroutine doesn't cancel its siblings.

### 3. Kotlin Flows
*   **Cold Flow**: A stream of data that only starts emitting when there's a collector.
*   **StateFlow**: A state-holding observable flow that emits the current and new state updates. Great for UI state.
*   **SharedFlow**: A highly configurable hot flow that can broadcast values to multiple consumers (e.g., Events).
*   **Operators**: `map`, `filter`, and `collect` - transforming and consuming data streams.

### 4. Advanced & Android Specifics
*   **Mutex**: Mutual exclusion for protecting shared mutable state from race conditions.
*   **Channels**: Communication primitives for passing values between coroutines.
*   **Select**: Waiting for multiple suspending functions and picking the first one that wins.
*   **callbackFlow**: Converting callback-based APIs (like GPS or Sensors) into modern Flows.
*   **repeatOnLifecycle**: Collecting flows safely in Android to avoid memory leaks and wasted resources when the app is in the background.

## 🏗️ Architecture

*   **UI Layer**: Jetpack Compose with a single-activity architecture.
*   **Examples Layer**: Modularized composables in the `examples` package.
*   **Navigation**: State-driven navigation within `MainActivity`.

## 🚀 Getting Started

1. Clone the repository.
2. Open in **Android Studio Jellyfish** or newer.
3. Sync Gradle and run on an emulator or physical device (API 24+).

## 📦 Dependencies

*   `kotlinx-coroutines-android`
*   `androidx-lifecycle-runtime-compose`
*   `androidx-compose-material3`
*   `androidx-navigation-compose`

---
Developed to make Coroutines easy to understand. Happy coding! 💻
