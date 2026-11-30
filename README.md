# R2Do Android Studio demo (Java)

## Included functionality
- Home page with car and motorcycle category shortcuts.
- Separate vehicle lists with sample daily prices.
- Booking detail dialog and rental-duration total calculation.
- Profile page with editable name, email, and phone.
- Credit-history placeholder.
- Notification preferences and additional-driver names saved locally.
- Password setup validation (demo only; does not save the password itself).
- Delete demo profile data and log-out confirmation.
- Bottom navigation between Home, Motorcycle, Car, and Profile.

## Open and run
1. Extract the ZIP.
2. Open the `R2DoAndroid` folder in Android Studio.
3. Let Gradle sync; use JDK 17 with Android Gradle Plugin 8.6.1.
4. Run on an emulator or Android device.

All UI is built in Java, with no third-party dependencies. Sample vehicles and prices are demo data. Booking does not contact a server or create a real reservation. The password feature is only a front-end demonstration; use a secure backend and proper password hashing for a real app.

## Added Favorites and Bookings features
- Add/remove a vehicle from Favorites from each vehicle card.
- Favorites screen shows saved vehicles and supports searching by vehicle name.
- Booking confirmation saves the selected vehicle, rental duration, and calculated total.
- Bookings screen lists saved bookings and allows cancelling a booking.
- Favorites and bookings are stored locally with SharedPreferences, so they remain after closing and reopening the app.

These are local demo features; they do not connect to a rental company or payment service.
