# SkinCareApp

**Android Skincare Product Application**

## 1. Project Description

SkinCareApp is an Android application developed using Kotlin and Jetpack Compose.
The application helps users explore skincare products, read ingredient information, save products, and manage their scan history.
Users can also take photos of cosmetic products, enter ingredients manually, and export their saved history to a CSV file.
The project was developed as part of a university mobile application development course.

## 2. Developer

**Asset Kozhan**

Role: Android Developer

Main contributions:
- Application design and navigation
- Kotlin and Jetpack Compose implementation
- REST API integration
- Room Database and CRUD operations
- DataStore preferences
- CameraX integration
- CSV file export
- Testing and documentation

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | User interface |
| Material Design 3 | UI components and design |
| MVVM | Application architecture |
| Navigation Compose | Navigation between screens |
| Retrofit | REST API communication |
| OkHttp | HTTP client |
| Gson | Convert JSON into Kotlin objects |
| Kotlin Coroutines | Asynchronous operations |
| StateFlow | Manage UI state |
| Coil 3 | Load product images |
| Room Database | Local data storage |
| KSP | Generate Room database code |
| Preferences DataStore | Save user settings |
| CameraX | In-app camera preview and photo capture |
| File Storage | Export data to CSV |
| Git and GitHub | Version control |

## 4. Main Features

### Home Screen

The Home Screen is the main page of SkinCareApp.

It includes:
- Navigation to different features
- Skincare Finder
- Product search
- Scan history access
- Popular cosmetic products
- Skincare information

### Products Screen

The Products Screen shows a local demonstration catalog of skincare products.

Users can open a product and view its information.

### Skincare Finder

Skincare Finder connects to the Open Beauty Facts API.

Users can:
- Load skincare products from the internet
- View product names
- View product brands
- Read ingredient information when available
- See product images

### Scanner Screen

The Scanner Screen allows users to:
- Open the camera
- Capture photos
- View captured photos
- Upload images from the gallery
- Enter ingredient names manually
- Choose a sample product for demonstration

CameraX is used for the in-app camera feature.

Automatic product recognition, OCR, and barcode scanning are not implemented.

### Scan Results Screen

The Scan Results Screen displays:
- Product name
- Brand
- Product image
- Ingredient overview
- Ingredient information
- Save button

Users can save demonstration products to their scan history.

### Ingredient Details Screen

This screen displays information about individual cosmetic ingredients.

It includes ingredient names, functions, and descriptions.

### Skin Profile Screen

Users can choose skin-related preferences.

The current skin profile is managed using ViewModel and StateFlow.

### Scan History Screen

The Scan History Screen allows users to:
- View saved products
- Search saved products
- Edit product notes
- Delete individual products
- Clear scan history
- Sort products by date
- Export saved history as a CSV file

## 5. Assignment 8 — REST API Integration

### API Information

SkinCareApp uses the **Open Beauty Facts REST API**.

Base URL:

https://world.openbeautyfacts.org/

API endpoint:

`api/v2/search`

The application sends GET requests using Retrofit.

The request uses the `en:skin-care` category and asks for up to 20 products.

Requested product fields:
- Product code
- Product name
- Brand
- Image URL
- Ingredients text

The actual number of returned products depends on the API response.

### API Architecture

**Retrofit API Service → Repository → ViewModel → StateFlow → Jetpack Compose UI**

Files used:
- `BeautyApiService.kt`
- `RetrofitClient.kt`
- `BeautyProductDto.kt`
- `BeautyRepository.kt`
- `BeautyProductsViewModel.kt`
- `BeautyProductsScreen.kt`

### API UI States

The application handles four UI states:

**Loading:** Shows a progress indicator while waiting for data.

**Success:** Displays the received products.

**Error:** Displays an error message if the request fails.

**Empty:** Displays a message if no products are returned.

A Retry button allows the user to repeat the request.

### Coil 3

Coil 3 is used to load product images from internet URLs.

Retrofit receives product data, and Coil displays the product images.

## 6. Assignment 9 — Room Database and DataStore

### Room Database

SkinCareApp uses Room Database to save product history locally.

Database name: `saved_scans_database`

Application table: `saved_scans`

The table contains:

| Column | Type | Description |
|---|---|---|
| productId | Int | Unique product ID |
| savedAt | Long | Time when the product was saved |
| note | String | User's product note |

Room also creates its internal `room_master_table` for schema verification.

### Room Components

- `SavedScanEntity.kt` — Database entity
- `SavedScanDao.kt` — Database queries
- `SavedScanDatabase.kt` — Database configuration
- `SavedScanRepository.kt` — Repository
- `ScanHistoryViewModel.kt` — History state and operations
- `ScanHistoryScreen.kt` — User interface

### CRUD Operations

**Create:** Save a product to the database.

**Read:** View saved products in Scan History.

**Update:** Edit the note of a saved product.

**Delete:** Delete one product or clear the history.

Room stores the information locally, so it remains available after restarting the application.

The Room table stores product IDs, timestamps, and notes. Product names, brands, and other details come from the local demonstration catalog.

### Preferences DataStore

DataStore saves the user's history sorting preference.

Available options:
- Newest first
- Oldest first

The preference is stored using the key `history_newest_first`.

When the user restarts the application, the saved preference is restored.

Files:
- `HistoryPreferencesRepository.kt`
- `HistoryPreferencesViewModel.kt`

### Why Room and DataStore?

Room is used for structured data and CRUD operations.

DataStore is used for small application settings.

## 7. Assignment 10 — Advanced Android Features

### Feature 1: CameraX

CameraX is used to provide camera functionality inside the application.

The CameraX implementation is designed to support:
- Live camera preview
- Taking photos
- Showing captured photos
- Retaking photos
- Switching cameras on supported devices
- Camera permission handling
- Camera error messages

Unlike the original system camera launcher, CameraX allows the application to manage the camera preview directly inside its own interface.

The captured photo is displayed in the Scanner Screen.

CameraX does not automatically recognize product names or ingredient text.

### Camera Permission

The application declares the Android camera permission:

`android.permission.CAMERA`

Camera permission is requested at runtime when needed.

### Feature 2: File Storage — CSV Export

SkinCareApp includes an export feature for saved scan history.

The export function converts saved product information into CSV format.

Exported fields:
- Product ID
- Product name
- Brand
- Saved date and time
- User note

Default filename:

`skincare_history.csv`

### How CSV Export Works

1. The user opens Scan History.
2. The user presses Export History.
3. Android opens the system file save dialog.
4. The user chooses a destination.
5. The application writes the CSV file.
6. The file can be opened using compatible spreadsheet or text applications.

The application uses Android's document creation mechanism to save the file.

No general storage permission is needed for this process.

### File Storage Benefits

- Users can keep a copy of their scan history.
- CSV files can be opened in Excel or Google Sheets.
- Users can choose where to save their data.
- Export does not require uploading personal scan history to a server.

## 8. Assignment 11 — Final Integration

The final project combines the features developed in previous assignments.

Main components:
- MVVM architecture
- Navigation Compose
- Retrofit REST API
- Gson JSON conversion
- Kotlin Coroutines
- StateFlow
- Room Database
- CRUD operations
- Preferences DataStore
- CameraX
- File Storage

Before final submission, the complete application must be tested to confirm that the features work together without major errors.

## 9. Application Architecture

SkinCareApp follows the MVVM architecture.

### Model

Contains application data.

Examples:
- Product
- ScanRecord
- BeautyProductDto
- SavedScanEntity

### View

Contains Jetpack Compose screens.

Examples:
- HomeScreen
- ProductsScreen
- ScannerScreen
- ScanResultsScreen
- ScanHistoryScreen
- BeautyProductsScreen

### ViewModel

Manages application state and UI logic.

Examples:
- ProductViewModel
- BeautyProductsViewModel
- ScanHistoryViewModel
- HistoryPreferencesViewModel
- SkinProfileViewModel

### Repository

Handles communication with external and local data sources.

Examples:
- BeautyRepository
- SavedScanRepository
- HistoryPreferencesRepository

### Data Flow

**REST API:**

API → Retrofit → Repository → ViewModel → Compose UI

**Room Database:**

Compose UI → ViewModel → Repository → DAO → Room

**DataStore:**

Compose UI → Preferences ViewModel → DataStore Repository → DataStore

## 10. Main Project Structure

The application uses the following packages:

**data/local** — Room Entity, DAO, and Database

**data/remote** — Retrofit API and JSON models

**data/repository** — Data repositories

**data/preferences** — DataStore preferences

**model** — Application data models

**view** — Jetpack Compose screens

**viewmodel** — Application state management

**navigation** — Navigation between screens

**ui/theme** — Application theme and colors

## 11. How to Run the Application

### Requirements

- Android Studio
- Android SDK
- Android Emulator or Android device
- Internet connection for API features
- Camera support for CameraX features

Minimum Android SDK: 24

### Installation

Clone the repository:

`git clone https://github.com/240103139-ui/SkinCareApp.git`

Open the SkinCareApp project in Android Studio.

Then:

1. Wait for Gradle Sync.
2. Select an Android Emulator or connected device.
3. Click Run.
4. Open the application.

The application uses internet access to load external cosmetic product data.

## 12. Manual Testing

### Test 1 — REST API

1. Open SkinCareApp.
2. Open Skincare Finder.
3. Check the loading indicator.
4. Check that the products are displayed.
5. Disable the internet connection.
6. Retry the API request.
7. Check the error message.
8. Enable the internet again and press Retry.

Expected result: The application handles API loading, success, empty, and error states.

### Test 2 — Room Database

1. Open a product from the local catalog.
2. Press Save.
3. Open Scan History.
4. Check that the product appears.
5. Edit its note.
6. Close and reopen the application.
7. Check that the product and note remain.
8. Delete the saved product.

Expected result: Room stores and updates product history.

### Test 3 — DataStore

1. Save two or more products.
2. Open Scan History.
3. Select Oldest first.
4. Close and reopen the application.
5. Check the selected order.
6. Change it to Newest first.

Expected result: The sorting preference remains saved.

### Test 4 — CameraX

1. Open Scanner.
2. Press Camera.
3. Allow camera permission.
4. Check the camera preview.
5. Take a photo.
6. Check the captured image.
7. Retake the photo.
8. Test camera switching if supported.

Expected result: CameraX captures and displays photos inside the application.

### Test 5 — CSV Export

1. Save a product.
2. Open Scan History.
3. Press Export History.
4. Choose Downloads.
5. Save the CSV file.
6. Check that the file exists.
7. Open the file using a compatible application.
8. Check the product information.

Expected result: The CSV file contains the saved product records.

## 13. Screenshots

## 13. Screenshots

### Home Screen
![Home Screen](screenshots/home.png)

### Skincare Finder — REST API
![REST API](screenshots/api.png)

### CameraX
![CameraX](screenshots/camera.png)

### Scan History — Room
![Scan History](screenshots/history.png)

### CSV Export
![CSV Export](screenshots/export.png)

## 14. Current Limitations

- Automatic ingredient OCR is not implemented.
- Barcode recognition is not implemented.
- The scanner does not automatically identify cosmetic products from photos.
- Some products and ingredient information use demonstration data.
- API products and local scan history use separate data sources.
- Skin profile preferences are not permanently stored.
- API functionality requires internet access.
- Camera availability depends on the device or emulator.
- Some devices may need an external application to open CSV files.

## 15. Future Improvements

Possible future improvements:
- OCR ingredient recognition
- Barcode scanning
- Automatic cosmetic identification
- More detailed ingredient analysis
- Persistent skin profile
- Integration of API products with Room history
- Improved search and filtering
- More product recommendations
- Better camera experience

## 16. Version Control

Git and GitHub are used to manage the project.

The project has separate development commits for:
- UI and navigation
- REST API integration
- Retrofit and Gson
- API ViewModel and UI states
- Coil image loading
- Room Database
- DAO and CRUD
- DataStore preferences
- Camera features
- File export
- Documentation

Repository:

https://github.com/240103139-ui/SkinCareApp

## 17. Final Summary

SkinCareApp demonstrates Android development using Kotlin, Jetpack Compose, and MVVM architecture.
The project combines remote API communication, local database storage, user preferences, camera functionality, and file export.
It demonstrates the use of Retrofit, Gson, Coil, Kotlin Coroutines, StateFlow, Room, DataStore, CameraX, and Android File Storage in one Android application.