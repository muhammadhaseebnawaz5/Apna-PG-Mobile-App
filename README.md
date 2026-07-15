<div align="center">

# 🏠 Apna PG — Apna Ghar, Apna Chain

### *Pakistan's Smart PG & Room Booking Platform*

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://android.com)
[![Java](https://img.shields.io/badge/Language-Java-ED8B00?logo=java&logoColor=white)](https://java.com)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com)
[![Material Design 3](https://img.shields.io/badge/UI-Material%20Design%203-6750A4?logo=material-design&logoColor=white)](https://m3.material.io)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207)-brightgreen)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Version-1.0-blue)](https://github.com/muhammadhaseebnawaz5/Apna-PG-Mobile-App)

> **Discover. Book. Stay.**
> A full-featured Android application connecting PG owners and tenants — built with Firebase, ML services, and Material Design 3.

</div>

---

## 📖 Table of Contents

- [About the App](#-about-the-app)
- [Key Features](#-key-features)
- [ML & AI Features](#-ml--ai-powered-features)
- [Technology Stack](#️-technology-stack)
- [Project Architecture](#-project-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Firebase Setup](#-firebase-setup)
- [Running with Local Emulators](#-running-with-local-emulators)
- [Database Schema](#-database-schema)
- [Testing the App](#-testing-the-app)
- [Debugging](#-debugging)
- [Contribution](#-contribution)
- [Roadmap](#-roadmap)
- [License](#-license)

---

## 📱 About the App

**Apna PG** is a premium, role-based Android application designed to modernize the traditional PG (Paying Guest) accommodation experience in Pakistan. It eliminates the hassle of manual search, phone calls, and paperwork by providing a one-stop platform for:

- 🏢 **Owners** — List, manage, and monetize their PG properties.
- 🧳 **Tenants** — Search, filter, book, and pay for rooms with ease.
- 🛡️ **Admins** — Oversee the platform, verify owners, and manage users.

Built on top of **Firebase** (Firestore, Auth, Storage, FCM) and integrated with **Google ML Kit** for smart features like CNIC verification, image analysis, fraud detection, and AI-powered property descriptions.

---

## ✨ Key Features

### 👤 For Tenants

| Feature | Description |
|---|---|
| 🔍 **Smart Search & Filter** | Search by city, price range, amenities, beds count, and availability |
| 🖼️ **Visual Room Tours** | High-quality image galleries for every PG listing |
| ⚡ **Instant Booking** | Send booking requests with date picker and automatic amount calculation |
| 💳 **Payment Integration** | Pay via JazzCash, Easypaisa, or Bank Transfer |
| 💬 **In-App Chat** | Real-time messaging with owners before and after booking |
| 🤖 **AI Chatbot** | Smart bot assistant to answer PG-related queries |
| 📍 **Google Maps** | View property locations on interactive maps |
| ⭐ **Reviews & Ratings** | Read verified community reviews with sentiment analysis |
| 📜 **Booking History** | Track all past and current booking statuses |

### 🏢 For Owners

| Feature | Description |
|---|---|
| ➕ **Effortless Listing** | Add rooms with photos, amenities, price, and bed count |
| 📊 **Owner Dashboard** | Real-time overview of rooms, bookings, and earnings |
| ✅ **Booking Management** | Accept or Reject tenant requests instantly |
| 💰 **Payment Approval** | Verify and approve payment submissions from tenants |
| 📋 **Earnings Tracker** | View payment history and revenue reports |
| 🔔 **Push Notifications** | Instant FCM alerts for new bookings and messages |
| 🤖 **AI Description Generator** | Auto-generate professional room descriptions with ML |
| 📈 **Demand Forecasting** | ML-based insights on booking trends |
| 💡 **Smart Pricing Engine** | AI-powered price suggestions based on market data |

### 🛡️ For Admins

| Feature | Description |
|---|---|
| 👥 **User Management** | View, verify, and manage all owners and tenants |
| 🏠 **Property Management** | Monitor and manage all listed properties |
| ✔️ **Owner Verification** | CNIC + document-based identity verification |
| 📑 **Reports & Analytics** | Platform-wide stats and activity reports |
| 💳 **Payment Monitoring** | Track all payment activity across the platform |
| 🚨 **Fraud Detection** | ML-powered system to flag suspicious activity |

---

## 🤖 ML & AI-Powered Features

Apna PG integrates **Google ML Kit** and custom ML services for a truly intelligent experience:

| Service | File | Capability |
|---|---|---|
| **Image Analysis** | `ImageAnalysisService.java` | Analyzes uploaded room images using ML Kit Image Labeling |
| **CNIC Verifier** | `MLCnicVerifier.java` | Reads CNIC text via ML Kit OCR for owner identity verification |
| **Payment Verifier** | `MLPaymentVerifier.java` | Detects and verifies payment screenshots using text recognition |
| **Fraud Detection** | `FraudDetectionSystem.java` | Flags suspicious booking patterns and user behavior |
| **Sentiment Analyzer** | `SentimentAnalyzer.java` | Analyzes tenant reviews to detect positive/negative feedback |
| **Description Generator** | `DescriptionGenerator.java` | Auto-generates professional room descriptions for owners |
| **Smart Pricing Engine** | `SmartPricingEngine.java` | Suggests optimal room pricing based on location and amenities |
| **Demand Forecasting** | `DemandForecasting.java` | Predicts booking demand trends for owners |
| **Search Engine** | `MLSearchEngine.java` | ML-enhanced search and relevance ranking |
| **Recommendation Engine** | `PropertyRecommendationEngine.java` | Personalized room recommendations for tenants |

---

## 🛠️ Technology Stack

| Category | Technology |
|:---|:---|
| **Language** | Java (Native Android) |
| **Architecture** | MVC (Model-View-Controller) |
| **UI Framework** | Material Design 3, XML Layouts, ConstraintLayout |
| **View Binding** | Android ViewBinding |
| **Backend (Auth)** | Firebase Authentication |
| **Backend (Database)** | Firebase Cloud Firestore (NoSQL) |
| **Backend (Storage)** | Firebase Storage (Images & Media) |
| **Push Notifications** | Firebase Cloud Messaging (FCM) |
| **Maps** | Google Maps SDK for Android |
| **ML / AI** | Google ML Kit (Image Labeling, Text Recognition / OCR) |
| **Image Loading** | Glide, Picasso |
| **Image Picker** | ImagePicker Library |
| **Circular Images** | CircleImageView |
| **Authentication** | Google Sign-In SDK |
| **Location** | Google Play Services Location |
| **Build System** | Gradle (compileSdk 36, minSdk 24, JDK 17) |
| **Dev Environment** | Android Studio + Firebase Local Emulators |

---

## 🗂️ Project Architecture

The app follows an **MVC (Model-View-Controller)** pattern with Firebase as the backend layer:

```
┌─────────────────────────────────────────────────────────┐
│                        UI LAYER                         │
│     Activities · Fragments · Adapters · XML Layouts     │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│                    LOGIC LAYER                          │
│     Services · ML Engines · Utils · FirebaseHelper      │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│                   DATA / BACKEND LAYER                  │
│   Firebase Auth · Firestore · Storage · FCM · Maps      │
└─────────────────────────────────────────────────────────┘
```

### Role-Based Navigation Flow

```
App Launch → SplashActivity
                │
                ├── Not Logged In → LoginActivity / RegisterActivity / RoleSelectionActivity
                │
                ├── Tenant → TenantDashboardActivity
                │              ├── RoomListActivity (Browse & Search)
                │              ├── RoomDetailActivity (View Details)
                │              ├── BookingActivity (Book Room)
                │              ├── PaymentActivity (Pay)
                │              ├── ChatActivity / BotChatActivity
                │              └── ChatListActivity
                │
                ├── Owner → OwnerDashboardActivity
                │              ├── AddRoomActivity (List a Room)
                │              ├── ManageRoomActivity (View My Listings)
                │              ├── BookingRequestsActivity (Manage Requests)
                │              ├── PaymentApprovalActivity (Verify Payments)
                │              └── EarningsActivity
                │
                └── Admin → AdminDashboardActivity
                               ├── UserManagementActivity
                               ├── PropertyManagementActivity
                               ├── OwnerVerificationActivity
                               ├── PaymentMonitoringActivity
                               └── ReportsActivity
```

---

## 📂 Project Structure

```
pgapp/
├── app/
│   ├── src/main/java/com/apna/pgapp/
│   │   │
│   │   ├── ApplicationClass.java          # App entry point & global config
│   │   │
│   │   ├── activities/
│   │   │   ├── owner/
│   │   │   │   ├── AddRoomActivity.java
│   │   │   │   ├── OwnerDashboardActivity.java
│   │   │   │   ├── BookingRequestsActivity.java
│   │   │   │   ├── PaymentApprovalActivity.java
│   │   │   │   ├── ManageRoomActivity.java
│   │   │   │   ├── OwnerRegisterActivity.java
│   │   │   │   ├── OwnerPaymentListActivity.java
│   │   │   │   └── EarningsActivity.java
│   │   │   │
│   │   │   ├── tenant/
│   │   │   │   ├── TenantDashboardActivity.java
│   │   │   │   ├── RoomListActivity.java
│   │   │   │   ├── BookingActivity.java
│   │   │   │   ├── PaymentActivity.java
│   │   │   │   ├── ChatListActivity.java
│   │   │   │   └── BookingStatusActivity.java
│   │   │   │
│   │   │   ├── LoginActivity.java
│   │   │   ├── RegisterActivity.java
│   │   │   ├── SplashActivity.java
│   │   │   ├── RoleSelectionActivity.java
│   │   │   ├── RoomDetailActivity.java
│   │   │   ├── ChatActivity.java
│   │   │   ├── BotChatActivity.java
│   │   │   ├── FilterActivity.java
│   │   │   ├── AllReviewsActivity.java
│   │   │   ├── PaymentDetailsActivity.java
│   │   │   ├── PaymentHistoryActivity.java
│   │   │   ├── OwnerVerificationActivity.java
│   │   │   ├── AdminDashboardActivity.java
│   │   │   ├── UserManagementActivity.java
│   │   │   ├── PropertyManagementActivity.java
│   │   │   └── ReportsActivity.java
│   │   │
│   │   ├── fragments/
│   │   │   ├── owner/
│   │   │   ├── tenant/
│   │   │   └── ProfileFragment.java
│   │   │
│   │   ├── adapters/
│   │   │   ├── RoomAdapter.java
│   │   │   ├── BookingAdapter.java
│   │   │   ├── ChatAdapter.java
│   │   │   └── ReviewAdapter.java
│   │   │
│   │   ├── models/
│   │   │   ├── Room.java
│   │   │   ├── User.java
│   │   │   └── Booking.java
│   │   │
│   │   ├── services/                      # ML & AI services
│   │   │   ├── ImageAnalysisService.java
│   │   │   ├── MLCnicVerifier.java
│   │   │   ├── MLPaymentVerifier.java
│   │   │   ├── FraudDetectionSystem.java
│   │   │   ├── SentimentAnalyzer.java
│   │   │   ├── DescriptionGenerator.java
│   │   │   ├── SmartPricingEngine.java
│   │   │   ├── DemandForecasting.java
│   │   │   ├── MLSearchEngine.java
│   │   │   ├── PropertyRecommendationEngine.java
│   │   │   └── MyFirebaseMessagingService.java
│   │   │
│   │   └── utils/
│   │       ├── FirebaseHelper.java
│   │       └── Constants.java
│   │
│   ├── src/main/res/
│   │   ├── layout/             # XML screen layouts
│   │   ├── drawable/           # Icons, backgrounds, gradients
│   │   ├── values/             # Colors, strings, themes
│   │   └── menu/               # Navigation menus
│   │
│   └── google-services.json    # Firebase config (NOT in version control)
│
├── firebase.json               # Firebase emulator configuration
├── firestore.rules             # Firestore security rules
├── storage.rules               # Storage security rules
├── build.gradle                # Root build configuration
└── settings.gradle             # Module settings
```

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version |
|---|---|
| Android Studio | Ladybug (2024.x) or newer |
| JDK | 17 |
| Git | Any recent version |
| Firebase CLI | Latest (`npm install -g firebase-tools`) |
| Node.js | LTS version (for Firebase CLI) |

### Installation

**1. Clone the Repository**
```bash
git clone https://github.com/muhammadhaseebnawaz5/Apna-PG-Mobile-App.git
cd Apna-PG-Mobile-App
```

**2. Open in Android Studio**
```
File → Open → Select the cloned folder → OK
```

**3. Configure Firebase** *(see Firebase Setup below)*

**4. Sync Gradle**
```
Android Studio will auto-sync, or:
File → Sync Project with Gradle Files
```

**5. Run the App**
```
Connect Android device (API 24+) or start an AVD emulator
Click the ▶️ Run button
```

---

## 🔥 Firebase Setup

### Option A: Local Emulators — FREE (Recommended for Development)

No billing. No cloud. All data stays on your machine.

**Step 1 — Install Firebase CLI:**
```bash
npm install -g firebase-tools
firebase login
```

**Step 2 — Start Emulators:**
```bash
cd path/to/pgapp
firebase emulators:start
```

Services started:

| Service | URL |
|---|---|
| 🔐 Auth Emulator | `localhost:9099` |
| 🗄️ Firestore | `localhost:8080` |
| 📦 Storage | `localhost:9199` |
| 🖥️ Emulator UI | http://127.0.0.1:4000 |

> ⚠️ Keep the emulator terminal running in the background while using the app.

**Step 3 — Run the App** (emulators must be running first)

The `ApplicationClass.java` automatically connects to local emulators in debug mode.

---

### Option B: Live Firebase Project (Production)

1. Go to [Firebase Console](https://console.firebase.google.com/) → Create new project
2. Register an Android app with package: `com.apna.pgapp`
3. Download `google-services.json` → Place in `app/` directory
4. Enable the following Firebase services:
   - **Authentication** → Email/Password + Google Sign-In
   - **Cloud Firestore** → Start in test mode
   - **Storage** → Start in test mode
   - **Cloud Messaging** → Enable FCM

---

## 🗄️ Database Schema

### Firestore Collections

```
users/{userId}
  ├── name: String
  ├── email: String
  ├── phone: String
  ├── role: String          # "owner" | "tenant" | "admin"
  ├── profileImageUrl: String
  ├── isVerified: Boolean
  └── createdAt: Timestamp

rooms/{roomId}
  ├── ownerId: String
  ├── title: String
  ├── description: String
  ├── location: String
  ├── pricePerMonth: Number
  ├── bedsCount: Number
  ├── features: Array       # ["WiFi", "AC", "Meals", ...]
  ├── images: Array         # Storage download URLs
  ├── availabilityStatus: String
  ├── averageRating: Number
  ├── latitude: Double
  ├── longitude: Double
  └── createdAt: Timestamp

bookings/{bookingId}
  ├── tenantId: String
  ├── ownerId: String
  ├── roomId: String
  ├── startDate: String
  ├── endDate: String
  ├── status: String        # "pending" | "approved" | "rejected"
  ├── amount: Number
  ├── paymentMethod: String
  └── createdAt: Timestamp

chats/{chatId}/messages/{messageId}
  ├── senderId: String
  ├── text: String
  └── timestamp: Timestamp

reviews/{reviewId}
  ├── userId: String
  ├── roomId: String
  ├── rating: Number        # 1.0 – 5.0
  ├── comment: String
  ├── sentiment: String     # "positive" | "negative" | "neutral"
  └── createdAt: Timestamp

payments/{paymentId}
  ├── bookingId: String
  ├── tenantId: String
  ├── ownerId: String
  ├── amount: Number
  ├── method: String        # "JazzCash" | "Easypaisa" | "Bank"
  ├── status: String        # "pending" | "approved" | "rejected"
  ├── proofImageUrl: String
  └── createdAt: Timestamp
```

---

## 🧪 Testing the App

### Quick Demo Flow

**As Tenant:**
1. Register → Select "Tenant" role
2. Browse rooms on the Home screen
3. Use Filter to search by city/price/amenities
4. Tap a room → View full details and reviews
5. Tap **"Book Now"** → Select dates → Confirm booking
6. Go to Payments → Upload payment proof (screenshot)
7. Chat with owner directly from room detail

**As Owner:**
1. Register → Select "Owner" role → Complete identity verification
2. From dashboard → Tap **"+"** → Add a new room with photo
3. Go to **Booking Requests** → Accept or Reject tenant requests
4. Go to **Payment Approval** → Verify tenant payment screenshots
5. View **Earnings** tab for revenue history

**As Admin:**
1. Use Admin Login (`AdminLoginActivity`) with admin credentials
2. Review pending **Owner Verification** requests (CNIC check)
3. Manage **Users** and **Properties** from the admin dashboard
4. Monitor **Payments** and view **Reports**

---

## 🐛 Debugging

### Logcat Filter Tags

| Tag | What It Shows |
|---|---|
| `SplashActivity` | App startup and session detection |
| `LoginActivity` | Authentication flow |
| `RegisterActivity` | User registration steps |
| `AddRoomActivity` | Room upload process |
| `FirebaseHelper` | Firebase connection status |
| `OwnerRoomsFragment` | Real-time room list updates |
| `ImageAnalysisService` | ML image processing logs |

### Common Success Logs
```
✅ Connected to Firebase Emulators!
✅ SUCCESS! Room saved to Firestore!
Real-time update: Rooms fetched: 5
=== addRoom() called ===
```

---

## 🤝 Contribution

Contributions are welcome!

1. **Fork** the repository
2. **Create** your feature branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Commit** your changes:
   ```bash
   git commit -m "feat: add amazing feature"
   ```
4. **Push** the branch:
   ```bash
   git push origin feature/your-feature-name
   ```
5. **Open a Pull Request** with a clear description

### Commit Message Convention
```
feat:     New feature
fix:      Bug fix
docs:     Documentation update
style:    Code formatting
refactor: Code restructuring
test:     Adding/fixing tests
chore:    Build or config changes
```

---

## 🗺️ Roadmap

- [x] Role-based Authentication (Owner / Tenant / Admin)
- [x] Room Listing & Management
- [x] Booking System with date validation & overlap check
- [x] Real-time In-app Chat
- [x] AI Chatbot assistant
- [x] Payment system (JazzCash / Easypaisa / Bank)
- [x] ML-powered CNIC Verification (OCR)
- [x] Fraud Detection System
- [x] Google Maps Integration
- [x] Push Notifications (FCM)
- [x] Smart Pricing Engine
- [x] Demand Forecasting
- [x] Property Recommendation Engine
- [ ] Full Google Maps navigation to PG
- [ ] Video tours for room listings
- [ ] Tenant rating/scoring system
- [ ] Deploy to Firebase Cloud (Production)
- [ ] Publish on Google Play Store

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

Developed with ❤️ by **Muhammad Haseeb Nawaz**

[![GitHub](https://img.shields.io/badge/GitHub-muhammadhaseebnawaz5-181717?logo=github)](https://github.com/muhammadhaseebnawaz5)

---

<div align="center">

*"Apna PG — Jahan Ghar Milta Hai, Wahan Chain Bhi."*

⭐ Star this repository if you found it helpful!

</div>
