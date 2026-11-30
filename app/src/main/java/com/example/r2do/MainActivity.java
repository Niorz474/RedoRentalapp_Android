package com.example.r2do;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
    private LinearLayout root;
    private SharedPreferences prefs;
    private String currentPage = "Home";
    private String vehicleType = "Car";

    private static class Vehicle {
        String name, type;
        int price;
        Vehicle(String name, String type, int price) {
            this.name = name; this.type = type; this.price = price;
        }
    }

    private final List<Vehicle> vehicles = new ArrayList<Vehicle>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("r2do_profile", MODE_PRIVATE);
        seedVehicles();
        showHome();
    }

    private void seedVehicles() {
        vehicles.add(new Vehicle("Toyota Avanza", "Car", 2800));
        vehicles.add(new Vehicle("Toyota Fortuner", "Car", 3500));
        vehicles.add(new Vehicle("Toyota Vios", "Car", 2500));
        vehicles.add(new Vehicle("Toyota Wigo", "Car", 2500));
        vehicles.add(new Vehicle("Yamaha NMAX 155", "Motorcycle", 900));
        vehicles.add(new Vehicle("Honda Click 125", "Motorcycle", 650));
        vehicles.add(new Vehicle("Yamaha Mio", "Motorcycle", 600));
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setTextColor(0xFF222222);
        t.setPadding(dp(4), dp(6), dp(4), dp(6));
        return t;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(12), dp(16), dp(12));
        return l;
    }

    private void beginPage(String title) {
        currentPage = title;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF2F2F2);
        TextView header = text("R2Do  |  " + title, 22, true);
        header.setTextColor(0xFFFFFFFF);
        header.setBackgroundColor(0xFF5C9200);
        header.setPadding(dp(18), dp(16), dp(12), dp(16));
        root.addView(header);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = vertical();
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(0xFF262626);
        nav.addView(button("Home", this::showHome), new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(button("Favorites", this::showFavorites), new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(button("Bookings", this::showBookings), new LinearLayout.LayoutParams(0, -2, 1));
        nav.addView(button("Profile", this::showProfile), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(nav);
        setContentView(root);
        activeContent = content;
    }

    private LinearLayout activeContent;

    private void showHome() {
        beginPage("Home");
        activeContent.addView(text("Where to?", 20, true));
        activeContent.addView(text("Choose a vehicle category to view available rentals.", 15, false));
        activeContent.addView(button("Browse Motorcycles", () -> showVehicles("Motorcycle")));
        activeContent.addView(button("Browse Cars", () -> showVehicles("Car")));
        activeContent.addView(button("My Favorites", this::showFavorites));
        activeContent.addView(button("My Bookings", this::showBookings));
        activeContent.addView(text("Available near you", 19, true));
        activeContent.addView(vehicleCard(vehicles.get(0)));
        activeContent.addView(vehicleCard(vehicles.get(4)));
        activeContent.addView(button("Open Profile", this::showProfile));
    }

    private void showVehicles(String type) {
        vehicleType = type;
        beginPage(type + " Rentals");
        activeContent.addView(text("Available " + type.toLowerCase(Locale.ROOT) + "s", 20, true));
        activeContent.addView(text("Tap Book to see the rental details.", 14, false));
        for (Vehicle v : vehicles) {
            if (v.type.equals(type)) activeContent.addView(vehicleCard(v));
        }
    }

    private View vehicleCard(Vehicle v) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(8), dp(12), dp(8));
        card.setBackgroundColor(0xFFFFFFFF);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, dp(5), 0, dp(8));
        card.setLayoutParams(cp);
        card.addView(text(v.name, 18, true));
        card.addView(text(v.type + " rental  •  ₱" + String.format(Locale.US, "%,d", v.price) + " / day", 15, false));
        card.addView(button(isFavorite(v) ? "♥ Remove Favorite" : "♡ Add to Favorites", () -> {
            toggleFavorite(v);
            if (currentPage.equals("Favorites")) showFavorites(); else showVehicles(v.type);
        }));
        card.addView(button("Book " + v.name, () -> showBooking(v)));
        return card;
    }

    private void showBooking(Vehicle v) {
        LinearLayout box = vertical();
        box.addView(text(v.name, 19, true));
        box.addView(text("Category: " + v.type, 15, false));
        box.addView(text("Price: ₱" + String.format(Locale.US, "%,d", v.price) + " per day", 15, false));
        EditText days = new EditText(this);
        days.setHint("Number of rental days");
        days.setInputType(InputType.TYPE_CLASS_NUMBER);
        days.setText("1");
        box.addView(days);
        new AlertDialog.Builder(this).setTitle("Rental details").setView(box)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Confirm Booking", (d, w) -> {
                int n;
                try { n = Integer.parseInt(days.getText().toString().trim()); }
                catch (Exception e) { n = 0; }
                if (n < 1 || n > 365) {
                    toast("Enter a rental duration from 1 to 365 days.");
                } else {
                    long total = (long) v.price * n;
                    Set<String> bookings = new HashSet<>(prefs.getStringSet("bookings", new HashSet<String>()));
                    String booking = v.name + "|" + v.type + "|" + v.price + "|" + n + "|" + total;
                    bookings.add(booking);
                    prefs.edit().putStringSet("bookings", bookings).apply();
                    toast("Booking saved! Total: ₱" + String.format(Locale.US, "%,d", total));
                    showBookings();
                }
            }).show();
    }

    private boolean isFavorite(Vehicle vehicle) {
        return prefs.getStringSet("favorites", new HashSet<String>()).contains(vehicle.name);
    }

    private void toggleFavorite(Vehicle vehicle) {
        Set<String> favorites = new HashSet<>(prefs.getStringSet("favorites", new HashSet<String>()));
        if (favorites.contains(vehicle.name)) {
            favorites.remove(vehicle.name);
            toast(vehicle.name + " removed from favorites.");
        } else {
            favorites.add(vehicle.name);
            toast(vehicle.name + " added to favorites.");
        }
        prefs.edit().putStringSet("favorites", favorites).apply();
    }

    private void showFavorites() {
        beginPage("Favorites");
        Set<String> favorites = prefs.getStringSet("favorites", new HashSet<String>());
        activeContent.addView(text("My Favorites", 22, true));
        activeContent.addView(text(favorites.size() + " vehicles saved", 14, false));
        EditText search = new EditText(this);
        search.setHint("Search favorites");
        activeContent.addView(search);
        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        activeContent.addView(results);
        Runnable refresh = () -> {
            results.removeAllViews();
            String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
            int count = 0;
            for (Vehicle vehicle : vehicles) {
                if (favorites.contains(vehicle.name) && vehicle.name.toLowerCase(Locale.ROOT).contains(query)) {
                    results.addView(vehicleCard(vehicle));
                    count++;
                }
            }
            if (count == 0) {
                results.addView(text("No favorites yet. Browse vehicles and tap Add to Favorites.", 16, false));
                results.addView(button("Browse Cars", () -> showVehicles("Car")));
                results.addView(button("Browse Motorcycles", () -> showVehicles("Motorcycle")));
            }
        };
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { refresh.run(); }
            public void afterTextChanged(android.text.Editable e) { }
        });
        refresh.run();
    }

    private void showBookings() {
        beginPage("Bookings");
        activeContent.addView(text("My Bookings", 22, true));
        Set<String> bookings = prefs.getStringSet("bookings", new HashSet<String>());
        activeContent.addView(text(bookings.size() + " booking(s)", 14, false));
        if (bookings.isEmpty()) {
            activeContent.addView(text("No bookings yet. Choose a car or motorcycle and confirm a booking.", 16, false));
            activeContent.addView(button("Browse Cars", () -> showVehicles("Car")));
            activeContent.addView(button("Browse Motorcycles", () -> showVehicles("Motorcycle")));
            return;
        }
        for (String item : new ArrayList<>(bookings)) {
            String[] parts = item.split("\\|");
            if (parts.length != 5) continue;
            String name = parts[0];
            String type = parts[1];
            String days = parts[3];
            String total = parts[4];
            activeContent.addView(text(name, 18, true));
            activeContent.addView(text(type + " • " + days + " day(s) • Total: ₱" + String.format(Locale.US, "%,d", Long.parseLong(total)), 15, false));
            activeContent.addView(button("Cancel Booking", () -> {
                Set<String> updated = new HashSet<>(prefs.getStringSet("bookings", new HashSet<String>()));
                updated.remove(item);
                prefs.edit().putStringSet("bookings", updated).apply();
                toast("Booking cancelled.");
                showBookings();
            }));
        }
    }

    private void showProfile() {
        beginPage("Profile");
        String name = prefs.getString("name", "Snowbear");
        String email = prefs.getString("email", "snowbearsamp1e@gmail.com");
        String phone = prefs.getString("phone", "+63 098 234 1223");
        activeContent.addView(text("Account: " + name, 22, true));
        activeContent.addView(text("Joined Oct 2026", 14, false));
        activeContent.addView(button("Edit Profile", this::editProfile));
        activeContent.addView(text("R2Do Credits", 19, true));
        activeContent.addView(text("₱" + String.format(Locale.US, "%.2f", prefs.getFloat("credits", 0f)), 26, true));
        activeContent.addView(button("Credit history", () ->
            new AlertDialog.Builder(this).setTitle("Credit history")
                .setMessage("No credit transactions yet.")
                .setPositiveButton("OK", null).show()));
        activeContent.addView(text("Contact", 19, true));
        activeContent.addView(text("Email: " + email, 15, false));
        activeContent.addView(text("Phone: " + phone, 15, false));
        activeContent.addView(text("Settings", 19, true));
        activeContent.addView(button("Change Password", this::changePassword));
        activeContent.addView(button("Notifications", this::notificationSettings));
        activeContent.addView(button("Additional Drivers", this::additionalDrivers));
        activeContent.addView(button("Delete My Account", this::deleteAccount));
        activeContent.addView(button("Log Out", () ->
            new AlertDialog.Builder(this).setTitle("Log out?")
                .setMessage("This demo will return to Home. It will not delete your profile.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log Out", (d, w) -> showHome()).show()));
    }

    private void editProfile() {
        LinearLayout box = vertical();
        EditText name = field("Name", prefs.getString("name", "Snowbear"));
        EditText email = field("Email", prefs.getString("email", "snowbearsamp1e@gmail.com"));
        email.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText phone = field("Phone", prefs.getString("phone", "+63 098 234 1223"));
        box.addView(name); box.addView(email); box.addView(phone);
        new AlertDialog.Builder(this).setTitle("Edit profile").setView(box)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (d, w) -> {
                String n = name.getText().toString().trim();
                String e = email.getText().toString().trim();
                String p = phone.getText().toString().trim();
                if (n.isEmpty() || e.isEmpty() || p.isEmpty() || !e.contains("@")) {
                    toast("Enter a name, valid email, and phone number.");
                } else {
                    prefs.edit().putString("name", n).putString("email", e).putString("phone", p).apply();
                    toast("Profile saved.");
                    showProfile();
                }
            }).show();
    }

    private EditText field(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint); e.setText(value);
        return e;
    }

    private void changePassword() {
        LinearLayout box = vertical();
        EditText p1 = field("New password (6+ characters)", "");
        p1.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText p2 = field("Confirm password", "");
        p2.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(p1); box.addView(p2);
        new AlertDialog.Builder(this).setTitle("Change password").setView(box)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (d, w) -> {
                String a = p1.getText().toString(), b = p2.getText().toString();
                if (a.length() < 6) toast("Password must be at least 6 characters.");
                else if (!a.equals(b)) toast("Passwords do not match.");
                else {
                    // Demo only: do not store a real password in plain text.
                    prefs.edit().putBoolean("passwordConfigured", true).apply();
                    toast("Password setup saved for this demo.");
                }
            }).show();
    }

    private void notificationSettings() {
        LinearLayout box = vertical();
        CheckBox push = new CheckBox(this);
        push.setText("Push notifications");
        push.setChecked(prefs.getBoolean("pushNotifications", true));
        CheckBox email = new CheckBox(this);
        email.setText("Email notifications");
        email.setChecked(prefs.getBoolean("emailNotifications", true));
        box.addView(push); box.addView(email);
        new AlertDialog.Builder(this).setTitle("Notification settings").setView(box)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (d, w) -> {
                prefs.edit().putBoolean("pushNotifications", push.isChecked())
                    .putBoolean("emailNotifications", email.isChecked()).apply();
                toast("Notification preferences saved.");
            }).show();
    }

    private void additionalDrivers() {
        EditText drivers = field("Driver names (separate with commas)", prefs.getString("drivers", ""));
        new AlertDialog.Builder(this).setTitle("Additional drivers").setMessage("Save the names of drivers for your rentals.")
            .setView(drivers).setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (d, w) -> {
                prefs.edit().putString("drivers", drivers.getText().toString().trim()).apply();
                toast("Additional drivers saved.");
            }).show();
    }

    private void deleteAccount() {
        new AlertDialog.Builder(this).setTitle("Delete account?")
            .setMessage("This clears the demo profile and settings stored on this device. Continue?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete", (d, w) -> {
                prefs.edit().clear().apply();
                toast("Demo profile data deleted.");
                showProfile();
            }).show();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
