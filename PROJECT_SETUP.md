# 🚀 Apna PG - University Project Setup Guide

## 📱 Project Overview
**Apna PG** - A Room Booking Android Application with Owner and Tenant dashboards.

---

## ✅ Current Setup Status

### 1. **Firebase Local Emulators** (Running Locally - FREE)
- ✅ Authentication Emulator: `localhost:9099`
- ✅ Firestore Emulator: `localhost:8080`
- ✅ Storage Emulator: `localhost:9199`
- ✅ Emulator UI: http://127.0.0.1:4000

### 2. **App Configuration**
- ✅ Connected to local emulators (no billing required)
- ✅ Password visibility toggle
- ✅ Real-time room updates
- ✅ Comprehensive error logging

---

## 🔧 How to Run the Project

### **Step 1: Start Firebase Emulators**
Open PowerShell/Terminal:
```bash
cd C:\Users\h\AndroidStudioProjects\pgapp
firebase emulators:start
```

Keep this terminal **running** in the background.

### **Step 2: Run the App**
1. Open Android Studio
2. Click the green **Play ▶️** button
3. Select your emulator/device
4. Wait for app to install and launch

### **Step 3: Test the App**

**A) Register as Owner:**
1. Click "Register"
2. Fill: Name, Email, Phone, Password
3. Select "Owner" role
4. Click "Register"

**B) Login:**
1. Enter registered email & password
2. Click "Login"

**C) Add a Room (Owner):**
1. Click **"+"** button (bottom-right)
2. Select image from camera/gallery
3. Fill:
   - Property Title (e.g., "2 BHK Apartment")
   - Location/Address (e.g., "Karachi")
   - Price (e.g., "2080")
   - Beds Status (e.g., "1")
4. Select amenities (WiFi, AC, Meals)
5. Click **"Publish Listing"**
6. ✅ Room appears in dashboard automatically!

**D) View Data in Emulator UI:**
1. Open browser: http://127.0.0.1:4000
2. Check:
   - **Authentication** → Registered users
   - **Firestore** → Rooms collection
   - **Storage** → Uploaded images

---

## 📂 Project Structure

```
pgapp/
├── app/
│   ├── src/main/java/com/apna/pgapp/
│   │   ├── activities/
│   │   │   ├── owner/          # Owner-specific activities
│   │   │   │   ├── AddRoomActivity.java
│   │   │   │   ├── OwnerDashboardActivity.java
│   │   │   ├── tenant/         # Tenant-specific activities
│   │   │   │   ├── TenantDashboardActivity.java
│   │   │   ├── LoginActivity.java
│   │   │   ├── RegisterActivity.java
│   │   ├── fragments/
│   │   │   ├── owner/          # Owner fragments
│   │   │   │   ├── OwnerRoomsFragment.java
│   │   ├── adapters/
│   │   │   ├── RoomAdapter.java
│   │   ├── models/
│   │   │   ├── Room.java
│   │   │   ├── User.java
│   │   ├── utils/
│   │   │   ├── FirebaseHelper.java  # Firebase connection
│   │   │   ├── Constants.java
│   ├── src/main/res/
│   │   ├── layout/             # XML layouts
│   │   ├── drawable/           # Icons & backgrounds
├── firebase.json                # Emulator configuration
├── firestore.rules              # Firestore security rules
├── storage.rules                # Storage security rules
```

---

## 🔍 Key Features Implemented

### ✅ Authentication
- Email/Password registration
- Role-based login (Owner/Tenant)
- Auto email pre-fill after registration
- Password visibility toggle

### ✅ Owner Dashboard
- Real-time room list (automatic updates)
- Add new rooms with image upload
- Bottom navigation (Home, Chat, Profile)

### ✅ Room Management
- Image upload to Firebase Storage
- Room details: title, location, price, beds, amenities
- Automatic dashboard refresh after upload

### ✅ Error Handling & Logging
- Comprehensive logcat messages
- Detailed error reporting
- Firebase connection status logs

---

## 🐛 Debugging

### View Logs in Android Studio:
1. Open **Logcat** tab (bottom)
2. Filter by tags:
   - `AddRoomActivity` - Room upload process
   - `FirebaseHelper` - Firebase connection
   - `OwnerRoomsFragment` - Room list updates
   - `RegisterActivity` - User registration

### Common Log Messages:
- ✅ `"✅ Connected to Firebase Emulators!"` - Emulator connected
- ✅ `"=== addRoom() called ==="` - Upload started
- ✅ `"✅ SUCCESS! Room saved to Firestore!"` - Upload complete
- ✅ `"Real-time update: Rooms fetched: X"` - Dashboard updated

---

## 📊 Firebase Emulator UI

### Access: http://127.0.0.1:4000

**What You Can See:**
- **Authentication Tab**: All registered users
- **Firestore Tab**: Collections (Users, Rooms, Bookings)
- **Storage Tab**: Uploaded room images

---

## 🎓 For University Presentation

### Demo Flow:
1. **Start emulators** (show terminal)
2. **Open Emulator UI** (show http://127.0.0.1:4000)
3. **Run app** on Android emulator
4. **Register** as Owner
5. **Login** with credentials
6. **Add a room** with image
7. **Show real-time update** in dashboard
8. **Show data** in Emulator UI (Firestore + Storage)

### Key Points to Mention:
- ✅ Local Firebase emulators (no billing)
- ✅ Real-time database sync
- ✅ Role-based authentication
- ✅ Material Design UI
- ✅ Clean architecture (activities, fragments, adapters)

---

## 🚀 Future Enhancements (Optional)

- [ ] Tenant can search and book rooms
- [ ] Chat between Owner and Tenant
- [ ] Payment integration
- [ ] Google Maps integration
- [ ] Push notifications
- [ ] Deploy to Firebase Cloud (production)

---

## 📝 Important Notes

### ⚠️ Remember:
1. **Always start emulators first** before running the app
2. Emulator terminal must stay **running**
3. Data is **local** - resets when emulators restart
4. For production, need Firebase Blaze plan (paid)

### ✅ What Works Locally:
- User registration & login
- Room upload with images
- Real-time dashboard updates
- All Firebase features (Auth, Firestore, Storage)

---

## 📞 Quick Reference Commands

```bash
# Start emulators
firebase emulators:start

# Check Java version
java -version

# Navigate to project
cd C:\Users\h\AndroidStudioProjects\pgapp
```

---

## ✨ Project Complete!

**Status:** ✅ Ready for university demo and presentation!

All features working locally with Firebase emulators. No billing required. Perfect for testing and demonstration.

---

**Good luck with your project! 🎉**
