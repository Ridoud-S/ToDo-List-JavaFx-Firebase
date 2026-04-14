# ToDo List App — Secure Task Management System

A robust, cross-platform desktop application for task management, built with **Java 21** and **JavaFX**. This project was developed as part of the *Advanced Programming Topics* course at the **National Technological Institute of Mexico (TecNM)**. 

The system leverages a cloud-native architecture with **Firebase Firestore**, ensuring real-time persistence while maintaining a high-performance UI through concurrent processing and professional design patterns.

## Key Features

* **Cloud Synchronization:** Real-time data persistence using Firebase Firestore.
* **Security First:** User authentication powered by **BCrypt** password hashing and isolated data access (users can only see their own tasks).
* **Asynchronous Processing:** All database I/O is handled via background threads (`JavaFX Task`) to prevent UI freezing.
* **Smart Filtering:** Real-time search and category filtering using `FilteredList` predicates.
* **Dynamic Analytics:** Visual representation of productivity (Task Status and Category distribution) using `PieChart` and `BarChart`, filtered by week, month, or year.
* **Professional Reporting:** Export filtered data to **PDF** (Apache PDFBox) and **Excel** (Apache POI) using scalable design patterns.

## Architecture & Design Patterns

I designed this application following a clean **Layered Architecture (MVC)** to ensure maintainability and scalability:

* **Singleton Pattern:** Implemented in `UserSession` to manage the authenticated user's state across different views.
* **DAO Pattern (Data Access Object):** Used to abstract Firestore operations from the business logic.
* **Strategy Pattern:** Encapsulates the reporting logic, making the system format-agnostic.
* **Factory Pattern:** Decouples the controller from specific report implementations, allowing the system to "manufacture" the required strategy (PDF or Excel) at runtime.
* **Observer Pattern:** Utilized through JavaFX Properties and Listeners for reactive UI updates.

## Tech Stack

* **Language:** Java 21
* **Framework:** JavaFX 17 (FXML & CSS)
* **Database:** Google Firebase Firestore
* **Security:** JBCrypt
* **Libraries:** * Apache PDFBox (PDF Generation)
    * Apache POI (Excel Generation)
    * Google Cloud SDK (Firestore Integration)

##  Screenshots & UI

The application features a modern, "SaaS-style" interface customized via **CSS**.
* **Sidebar Navigation:** Clean access to Tasks, Statistics, and Session management.
* **Reactive Dashboard:** Dynamic table with data-binding and context-aware CRUD controls.
* **Interactive Charts:** Animated charts that respond to temporal stream processing.

## Installation & Setup

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/your-username/TodoListApp.git](https://github.com/your-username/TodoListApp.git)
    ```
2.  **Firebase Configuration:**
    * Place your `serviceAccountKey.json` in `src/main/resources/`.
    * The `FirebaseConnection` singleton will automatically initialize the SDK.
3.  **Build with Maven:**
    ```bash
    mvn clean install
    ```
4.  **Run the App:**
    ```bash
    mvn javafx:run
    ```

## Concurrency Logic

To comply with the highest standards of GUI development, I ensured that the **JavaFX Application Thread** is never blocked. Every network request to Firestore is wrapped in a `javafx.concurrent.Task`, running on a separate thread. Success and failure callbacks are then used to safely bridge results back to the UI thread.

## Author

**Jaime Alejandro Serrano Vázquez** *Systems Engineering Student* Instituto Tecnológico de Celaya (TecNM)

---
*Developed with ❤️ as a demonstration of Advanced Object-Oriented Programming and Cloud Integration.*
