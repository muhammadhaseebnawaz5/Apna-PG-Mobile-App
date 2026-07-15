# Apna PG Application - Project Report

## 1. Project Overview
"Apna PG" is a comprehensive Android application designed to bridge the gap between PG (Paying Guest) owners and potential tenants. The app provides a platform for owners to list their properties, manage bookings, and communicate with tenants. For tenants, it offers an easy way to search for PGs, view details, book stays, and maintain a history of their bookings.

### Key Features:
- **User Authentication**: Secure login and registration for both Owners and Tenants using Firebase Authentication.
- **PG Management**: Owners can add, edit, and delete room listings with details like price, amenities, and photos.
- **Room Discovery**: Tenants can browse available rooms, filter by location/price, and view detailed information.
- **Booking System**: Streamlined booking process with status tracking (Pending, Approved, Rejected).
- **In-app Chat**: Real-time communication between owners and tenants.
- **Profile Management**: Users can manage their personal information and view their activity history.

## 2. Technical Architecture
The application is built using the **Model-View-Controller (MVC)** architectural pattern, leveraging **Firebase** for backend services.

- **Backend**: Firebase Authentication (User management), Firebase Realtime Database/Firestore (Data storage), and Firebase Storage (Images).
- **UI Components**: XML-based layouts with Material Design 3 for a modern and premium feel.
- **Data Binding**: RecyclerViews with custom adapters for dynamic light-weight lists.

---

## 3. Core Application Files

### [ApplicationClass.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/ApplicationClass.java)
- **Purpose**: This is the entry point of the application (as defined in AndroidManifest).
- **Logic**: It initializes global application-level configurations.
- **Functions**: Sets up Firebase and any global state needed throughout the app's lifecycle.

### [BaseActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/BaseActivity.java)
- **Purpose**: A parent class for all activities to provide common functionality and avoid code duplication.
- **Logic**: Handles common UI setup, permission checking, and network status monitoring.
- **Functions**:
    - `showProgressDialog()`: Shows a loading spinner during network operations.
    - `hideProgressDialog()`: Hides the spinner once the operation is complete.
    - `showErrorSnackBar()`: Displays error messages to the user in a consistent way.

### [SplashActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/SplashActivity.java)
- **Purpose**: The first screen the user sees, used for branding and checking session state.
- **Logic**: It shows the splash screen for a few seconds and then checks if a user is already logged in. If yes, it redirects to their respective dashboard; otherwise, it goes to the Login screen.
- **Functions**:
    - `onCreate()`: Initializes the splash timer.
    - `checkUserStatus()`: Determines if the user is a Tenant, Owner, or Admin based on their Firebase profile and routes them accordingly.

### [LoginActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/LoginActivity.java)
- **Purpose**: Handles user authentication.
- **Logic**: Validates user credentials against Firebase Authentication.
- **Functions**:
    - `onLoginClicked()`: Triggered when the user clicks the login button. Validates email/password format.
    - `signInWithFirebase()`: Performs the actual sign-in operation.
    - `fetchUserRoleAndNavigate()`: After login, it fetches the user's role from the database to decide which dashboard to open.

### [RegisterActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/RegisterActivity.java)
- **Purpose**: Allows new users to create an account.
- **Logic**: Collects user details (Name, Email, Password, Role) and creates a new account in Firebase.
- **Functions**:
    - `onRegisterClicked()`: Validates all input fields.
    - `registerUserInFirebase()`: Calls Firebase Auth to create the user account.
    - `saveUserToDatabase()`: Saves additional user info (role, name) to the Realtime Database/Firestore.

---

## 4. Owner Module (Owner Documentation)

### [OwnerDashboardActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/owner/OwnerDashboardActivity.java)
- **Purpose**: The main hub for PG owners.
- **Logic**: Uses a `BottomNavigationView` to switch between different fragments (Rooms, Bookings, Profile).
- **Functions**:
    - `onCreate()`: Sets up the navigation listener.
    - `loadFragment()`: Utility to swap fragments in the dashboard's container.

### [AddRoomActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/owner/AddRoomActivity.java)
- **Purpose**: Allows owners to list a new room.
- **Logic**: Collects details like title, description, price, and features. It uses an image picker to select a room photo, uploads it to Firebase Storage, and then saves the room metadata to Firestore.
- **Functions**:
    - `addRoom()`: Validates input and starts the upload process.
    - `uploadImage()`: Handles the asynchronous upload of the selected image.
    - `saveRoomToFirestore()`: Final step that stores the room data in the database.

### [ManageRoomActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/owner/ManageRoomActivity.java)
- **Purpose**: Provides a list of all rooms owned by the current user.
- **Logic**: Fetches rooms filtering by `ownerId` and displays them in a `RecyclerView`.
- **Functions**:
    - `loadData()`: Queries Firestore for rooms belonging to the logged-in owner.
    - `setupRecyclerView()`: Connects the `RoomAdapter` to the view.

### [OwnerRoomsFragment.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/fragments/owner/OwnerRoomsFragment.java)
- **Purpose**: Displays the owner's listings inside the dashboard.
- **Logic**: Similar to `ManageRoomActivity`, it fetches and lists rooms but operates within the dashboard fragment lifecycle.

### [OwnerBookingsFragment.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/fragments/owner/OwnerBookingsFragment.java)
- **Purpose**: Shows booking requests sent by tenants for the owner's rooms.
- **Logic**: Fetches bookings where the room's owner matches the current user.
- **Functions**:
    - `fetchBookings()`: Loads data from the `bookings` collection.
    - `updateBookingStatus()`: Allows the owner to Accept or Reject a request.

---

## 5. Tenant Module (Tenant Documentation)

### [TenantDashboardActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/tenant/TenantDashboardActivity.java)
- **Purpose**: The main hub for PG seekers (Tenants).
- **Logic**: Manages a `BottomNavigationView` to navigate between the Home feed, Booking history, and Profile.
- **Functions**:
    - `onCreate()`: Initializes the navigation and loads the `TenantHomeFragment` by default.

### [RoomListActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/tenant/RoomListActivity.java)
- **Purpose**: Displays a searchable list of all available PG rooms.
- **Logic**: Filters rooms from Firestore that have an `availabilityStatus` of "available".
- **Functions**:
    - `loadData()`: Queries the `rooms` collection in Firestore.
    - `onRoomClicked()`: Navigates to the detailed view of the selected room.

### [BookingActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/tenant/BookingActivity.java)
- **Purpose**: The screen where a tenant confirms a room booking and provides payment details.
- **Logic**: Users select start and end dates. The app calculates the total amount based on the room's monthly price. It then validates if the room is available for those dates before submitting the request.
- **Functions**:
    - `showDatePicker()`: Opens a calendar dialog for date selection.
    - `calculateTotalAmount()`: Logic to compute the total price based on duration.
    - `submitBooking()`: Checks for overlapping bookings and uploads the booking request to Firestore.

### [TenantHomeFragment.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/fragments/tenant/TenantHomeFragment.java)
- **Purpose**: The landing page for tenants, showing featured or recommended PGs.
- **Logic**: Fetches a subset of available rooms to show a quick preview.

### [TenantBookingsFragment.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/fragments/tenant/TenantBookingsFragment.java)
- **Purpose**: Lists all booking requests sent by the tenant.
- **Logic**: Each item shows the room name, dates, and the current status (Pending, Approved, etc.).

---

## 6. Common Modules (Shared Files)

### [ChatActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/ChatActivity.java)
- **Purpose**: Real-time messaging between owner and tenant.
- **Logic**: Uses a Firestore snapshot listener to detect new messages instantly. Each message is stored with a unique `chatId` formed by the room, sender, and receiver IDs.
- **Functions**:
    - `loadData()`: Sets up the real-time listener.
    - `sendMessage()`: Validates and uploads the message to the `chats` collection.

### [RoomDetailActivity.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/activities/RoomDetailActivity.java)
- **Purpose**: Displays full details of a specific room listing.
- **Logic**: Shows the room image, price, location, description, and features. It also calculates and displays the average rating based on reviews.
- **Functions**:
    - `displayRoomDetails()`: Populates the UI with data from the `Room` object.
    - `loadReviews()`: Fetches all reviews for this room to show in the list.

### [ProfileFragment.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/fragments/ProfileFragment.java)
- **Purpose**: Shows user account details and provides a logout option.
- **Functions**:
    - `loadUserProfile()`: Fetches current user info (name, email, phone) from Firestore.
    - `logout()`: Signs the user out of Firebase and returns to the Login screen.

---

## 7. Adapters (RecyclerView Bridges)
Adapters are responsible for taking a list of data models and converting them into visible items in a list.

### [RoomAdapter.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/adapters/RoomAdapter.java)
- **Work**: Binds `Room` data to `item_room.xml`. It shows the image, title, and price.
- **Function**: `onBindViewHolder()` - sets the data for each individual list item.

### [BookingAdapter.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/adapters/BookingAdapter.java)
- **Work**: Displays booking requests. Used by both owners and tenants.
- **Function**: Handles status buttons (Accept/Reject) for owner-side items.

### [ChatAdapter.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/adapters/ChatAdapter.java)
- **Work**: Manages two different layouts (`item_message_sent.xml` and `item_message_received.xml`) to create a chat bubble effect.

### [ReviewAdapter.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/adapters/ReviewAdapter.java)
- **Work**: Binds user reviews and ratings to the room detail screen.

---

## 8. Models (Data Structures)
Models define how data is structured when being passed around the app or saved to Firebase.

### [Room.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/models/Room.java)
- **Purpose**: Represents a PG listing.
- **Fields**: `roomId`, `ownerId`, `title`, `description`, `pricePerMonth`, `features` (List), `images` (List), `availabilityStatus`.

### [User.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/models/User.java)
- **Purpose**: Represents a registered user (Tenant/Owner/Admin).
- **Fields**: `userId`, `name`, `email`, `phone`, `role`.

### [Booking.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/models/Booking.java)
- **Purpose**: Represents a booking request/approval.
- **Fields**: `bookingId`, `userId`, `roomId`, `startDate`, `endDate`, `status`, `amount`.

---

## 9. Utility Classes (Helper Logic)

### [FirebaseHelper.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/utils/FirebaseHelper.java)
- **Work**: Centralized class for Firebase operations.
- **Functions**:
    - `uploadImage()`: Handles Firebase Storage uploads.
    - `checkOverlappingBookings()`: Logic to prevent double-booking a room on the same dates.
    - `sendNotificationToUser()`: Helper to trigger push notifications.

### [Constants.java](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/java/com/apna/pgapp/utils/Constants.java)
- **Work**: Stores all hardcoded strings like collection names (`Users`, `Rooms`), roles, and status types to avoid typos.

---

---

## 10. Detailed UI Resources (Layout XMLs)
Each layout file defines the structure of a screen or a part of a screen.

### [activity_login.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/activity_login.xml)
- **Description**: The login screen UI.
- **Key Components**:
    - `bg_gradient` (Header): A blue-themed gradient at the top.
    - `emailInput` (TextInputEditText): Field for entering the email.
    - `passwordInput` (TextInputEditText): Field for the password with a toggle to show/hide.
    - `loginButton` (MaterialButton): The primary action button.
    - `forgotPasswordLink` & `registerLink`: Clickable texts for navigation.

### [activity_register.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/activity_register.xml)
- **Description**: The registration screen for new users.
- **Key Components**:
    - `nameInput`, `emailInput`, `phoneInput`, `passwordInput`: Basic user details fields.
    - `roleGroup` (RadioGroup): Contains `tenantRadio` and `ownerRadio` for role selection.
    - `registerButton`: Submits the registration form.

### [activity_add_room.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/activity_add_room.xml)
- **Description**: Form for owners to add a new room listing.
- **Key Components**:
    - `imagePickerCard`: A card that, when tapped, opens the gallery to pick a room photo.
    - `roomImagePreview`: Shows the selected image.
    - `titleInput`, `locationInput`, `priceInput`: Property details.
    - `featuresChipGroup`: A set of chips (WiFi, AC, Meals) that can be checked by the owner.
    - `btnSaveRoom`: Publishes the room listing.

### [activity_room_detail.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/activity_room_detail.xml)
- **Description**: A scrollable detailed view of a PG room.
- **Key Components**:
    - `roomImage`: Large banner image of the property.
    - `card_host_info`: Shows owner details and a chat button (`btnChatOwner`).
    - `roomPrice`, `roomLocation`, `averageRating`: Summary information.
    - `reviewsRecyclerView`: A list showing user reviews at the bottom.
    - `fabBook` (Extended FAB): The "Book Now" button that follows the user as they scroll.

### [activity_booking.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/activity_booking.xml)
- **Description**: Handles the checkout process.
- **Key Components**:
    - `iv_room_thumbnail`: Small preview of the room being booked.
    - `startDateInput`, `endDateInput`: Fields for selecting the stay duration.
    - `paymentMethodSpinner`: Dropdown for selecting JazzCash, Easypaisa, or Bank.
    - `totalAmountText`: Dynamically updated total price.
    - `btnConfirmBooking`: Finalizes the request.

### [fragment_tenant_home.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/fragment_tenant_home.xml)
- **Description**: The main screen for tenants after logging in.
- **Key Components**:
    - `searchBar` (CardView): A visual trigger for the search functionality.
    - `featuredRecyclerView`: A horizontal list for "Featured" properties.
    - `nearbyRecyclerView`: A vertical list for "Near You" properties.

### [activity_chat.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/activity_chat.xml)
- **Description**: The interface for one-on-one messaging.
- **Key Components**:
    - `chatToolbar`: Shows the other user's name and profile picture.
    - `recyclerViewChat`: Displays the conversation history.
    - `messageInput` (EditText): Where the user types their message.
    - `sendButton`: Sends the entered text.

### [item_room.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/item_room.xml)
- **Description**: A single card representing a room in a list.
- **Key Components**:
    - `roomImage`: Thumbnail of the property.
    - `roomTitle`, `roomLocation`, `roomPrice`: Core property info.
    - `roomRating`: Displays the average star rating.

### [item_booking.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/item_booking.xml)
- **Description**: Represents a booking record in a list.
- **Key Components**:
    - `userName`: Shows who made the booking (or the owner).
    - `status`: Displays current state (Pending, Confirmed, Rejected).
    - `approveButton` & `rejectButton`: Only visible to owners to manage requests.

### [item_message_sent.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/item_message_sent.xml) & [item_message_received.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/layout/item_message_received.xml)
- **Description**: Defines the look of chat bubbles.
- **Logic**: Sent messages are aligned to the right with a specific background, while received messages are aligned to the left.

---

## 11. Detailed Resource Files (Drawables)
Drawables define the visual styling, including backgrounds, shapes, and icons.

### [bg_gradient.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/drawable/bg_gradient.xml)
- **Work**: A linear gradient using three shades of blue (at 135 degrees).
- **Purpose**: Used as the header background in Login and Register activities to give a premium look.

### [bg_button_primary.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/drawable/bg_button_primary.xml)
- **Work**: A state-list selector that changes color when pressed.
- **Purpose**: Provides a consistent 12dp rounded corner look for all primary buttons in the app.

### [bg_card.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/drawable/bg_card.xml)
- **Work**: A white rectangle with 12dp rounded corners and a thin gray border.
- **Purpose**: Used as a background for standard information cards.

### [bg_message_sent.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/drawable/bg_message_sent.xml) & [bg_message_received.xml](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/drawable/bg_message_received.xml)
- **Work**: Custom shapes with asymmetrical rounded corners.
- **Purpose**: Creates the "speech bubble" effect. Sent messages have a blue background, while received ones are off-white with a border.

### [Icons (Vector Assets)](file:///c:/Users/h/AndroidStudioProjects/pgapp/app/src/main/res/drawable)
- `ic_search.xml`: Used in the search bar.
- `ic_home.xml`, `ic_bookings.xml`, `ic_person.xml`: Used in the bottom navigation menu.
- `ic_upload.xml`: Used in the "Add Room" screen for image uploads.
- `ic_star.xml`: Used for displaying ratings.

---

## 12. Conclusion
The "Apna PG" app is a robust, role-based platform built with modern Android practices. Every file—from the complex logic in Activities to the fine-tuned XML layouts and custom drawables—works together to provide a seamless user experience for managing PG accommodations.

---

## 11. Conclusion
The "Apna PG" app is a robust, role-based platform built with modern Android practices. Every file plays a specific role, from data modeling and UI presentation to real-time backend synchronization via Firebase.
