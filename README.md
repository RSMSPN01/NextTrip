# NextTrip

An Android bus ticket booking app. Search intercity buses, pick seats on a live seat map, enter passenger details, pay (mocked) and get a ticket with a QR code. Built with Kotlin, Jetpack Compose and Firebase, with no custom backend: the booking logic runs as a Firestore transaction guarded by security rules.

## Screenshots

<p align="center">
  <img src="app/demoImages/Screenshot_2026-12-23-17-12-13-296_com.rsmspn.nexttrip.jpg" width="230" alt="NextTrip Screenshot 1" />
  <img src="app/demoImages/Screenshot_2026-12-23-17-12-17-910_com.rsmspn.nexttrip.jpg" width="230" alt="NextTrip Screenshot 2" />
  <img src="app/demoImages/Screenshot_2026-12-23-17-12-38-777_com.rsmspn.nexttrip.jpg" width="230" alt="NextTrip Screenshot 3" />
</p>

<p align="center">
  <img src="app/demoImages/Screenshot_2026-12-23-17-12-41-154_com.rsmspn.nexttrip.jpg" width="230" alt="NextTrip Screenshot 4" />
  <img src="app/demoImages/Screenshot_2026-12-23-17-12-42-975_com.rsmspn.nexttrip.jpg" width="230" alt="NextTrip Screenshot 5" />
  <img src="app/demoImages/Screenshot_2026-12-23-17-12-46-030_com.rsmspn.nexttrip.jpg" width="230" alt="Digital Ticket" />
</p>

## Features

- Email/password and Google sign-in (Credential Manager), with persistent sessions and sign-out
- Search by origin, destination and date. Filter by AC or Non-AC, sort by price or departure time. Trips that already left today are hidden, and arrivals after midnight show "+1 day"
- Live seat map driven by a Firestore snapshot listener. Booked seats are disabled, a booking is limited to 6 seats, and seats someone else books while you choose are dropped with a message
- Passenger forms with validation, and a mock payment flow with cancel and a simulated-failure switch
- Atomic, idempotent booking through a Firestore transaction
- My bookings list and a ticket screen with a QR code
- Profile editing (name, phone) and a System, Light or Dark theme saved with DataStore

## Tech stack

| Area | Choice |
|---|---|
| Language and UI | Kotlin, Jetpack Compose, Material 3 |
| Navigation | Navigation Compose with type-safe routes |
| Architecture | MVVM with unidirectional state, repository interfaces, Hilt |
| Async | Coroutines and Flow (snapshot listeners wrapped in `callbackFlow`) |
| Backend | Firebase Auth, Cloud Firestore, Crashlytics (Spark plan) |
| Sign-in | Email/password, Google Sign-In through Credential Manager |
| Local storage | DataStore Preferences |
| QR codes | ZXing |
| Tests | JUnit, Turbine, coroutines-test, fake repositories |

## Architecture

```
app/src/main/java/com/example/nexttrip/
  ui/          screens by feature, each with a @HiltViewModel
  data/
    model/     Firestore data classes (Trip, Booking, Passenger, UserProfile)
    repository/ interfaces and Firebase implementations
  di/          Hilt modules that bind the repositories
  navigation/  type-safe routes and the NavHost
  util/        shared helpers (cities, formatting)
seed/          Node script that fills Firestore with sample trips
```

- **UI layer:** composables plus a `@HiltViewModel` that exposes a `StateFlow` of UI state (Loading, Error, Empty, Success) and sends one-shot events through a `Channel`.
- **Data layer:** `AuthRepository`, `TripRepository`, `BookingRepository` and `UserRepository` are interfaces with Firebase implementations. ViewModels depend only on the interfaces, so tests use fakes and the backend can be replaced later without touching the UI. Repositories return `Result<T>` and never swallow coroutine cancellation.
- **Models:** Firestore data classes with default values. The R8 keep rule in `keepRules/rules.keep` is required for release builds.
- **Booking flow:** BusDetails, Passenger and Payment form a nested navigation graph that shares one `BookingViewModel`. Confirmation lives outside the graph, so the whole flow can be cleared from the back stack after a successful booking.

## Firestore data model

| Collection | Document ID | Fields |
|---|---|---|
| `users` | auth uid | name, email, phone, createdAt |
| `trips` | deterministic, e.g. `chandigarh_delhi_2026-12-12_0600` | from, to, date (`yyyy-MM-dd`), departureTime and arrivalTime (`HH:mm`), price, busName, busType (`AC` or `NON_AC`), amenities, totalSeats, bookedSeats |
| `bookings` | generated once per payment attempt | userId, tripId, seats, passengers, contactNumber, amount, status, paymentId, createdAt (server time), a copy of the trip summary (route, date, times, bus) |

## Booking transaction

`FirebaseBookingRepository.createBooking` runs one Firestore transaction:

1. Read the booking document by the ID generated for this payment attempt. If it exists, return it, which makes a retry idempotent.
2. Read the trip. If any chosen seat is already in `bookedSeats`, throw `SeatsUnavailableException(seats)`.
3. Update `trips.bookedSeats` (union with the chosen seats) and create the booking document.

Everything commits or nothing does, so two users cannot book the same seat.

## Security rules

The rules the app is built against are in [`firestore.rules`](firestore.rules):

- **users:** a user can read and write only their own document.
- **trips:** any signed-in user can read. Clients cannot create or delete trips. An update may change only `bookedSeats`, may only add seats, and cannot add more than 6 at a time or exceed `totalSeats`.
- **bookings:** a user can read only their own bookings and create a booking only with their own `userId` and 1 to 6 seats. Bookings cannot be updated or deleted. Reading a document that does not exist is allowed, which the idempotency check needs.

## Design decisions

- **Spark plan, no server.** Seat safety comes from a transaction plus security rules instead of Cloud Functions. This keeps the project free to run, and the repository interfaces keep a later move to a server cheap.
- **Bus details inside each trip.** There is no separate buses collection, so search, the AC filter and the ticket need no joins.
- **Equality queries with in-memory sorting.** No composite indexes are needed, which keeps setup to a single seed command. Result sets are small.
- **Fixed city list.** Origin and destination come from dropdowns, so a typo can never produce an empty result.

## Setup

1. Create a Firebase project and add an Android app with package `com.example.nexttrip`. Rename the package before a real release and register the new one.
2. Enable the Email/Password and Google sign-in providers. Add your debug SHA-1 (`./gradlew signingReport`) to the Android app in Firebase.
3. Create a Firestore database and publish the rules from `firestore.rules`.
4. Download `google-services.json` into `app/` (it is gitignored). The Google services plugin also generates `default_web_client_id` from it. Download it again after adding any new SHA-1.
5. Seed the sample trips. Create a service account key (Firebase console, Project settings, Service accounts), save it as `seed/serviceAccountKey.json` (gitignored), then run:
   ```
   cd seed && npm install && node seed.js
   ```
   The script writes about 77 trips for the next 7 days on Chandigarh to Delhi, Delhi to Chandigarh, Chandigarh to Shimla and Delhi to Jaipur. It is safe to re-run, because document IDs are deterministic. Run it again when the dates run out.
6. Build and test:
   ```
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

### Release signing

Create `keystore.properties` in the project root (gitignored):

```
storeFile=release.jks
storePassword=...
keyAlias=nexttrip
keyPassword=...
```

Without that file, release builds are unsigned and debug builds are unaffected. Never commit the keystore. Add the release SHA-1 to Firebase, otherwise Google Sign-In will not work in release builds.

## Known limits

- **Payment is mocked.** The plan is Razorpay with server-side verification once the project moves to the Blaze plan.
- **No server-side proof of payment.** The rules cannot prove that seats added to a trip belong to a real, paid booking. They only guarantee that seats can be added and never removed or altered otherwise. A malicious client could still reserve seats.
- **No seat holds.** Seats are reserved only at booking time, so someone else can take a seat while you fill in passenger details. You are told and sent back to seat selection.
- **No real phone login.** SMS verification needs the Blaze plan, so email and Google sign-in are used. The phone number is only stored as contact information.
- **Not included:** cancellation and refunds, forgot password, email verification.

## Roadmap

1. Move to the Blaze plan: Cloud Functions with Razorpay order creation and signature verification
2. Seat holds with expiry
3. Phone OTP login
4. Automated security rules tests on the Firebase emulator
5. Hindi localisation
6. Play Store release with CI
 
