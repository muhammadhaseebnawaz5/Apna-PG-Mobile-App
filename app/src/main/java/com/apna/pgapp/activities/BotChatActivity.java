package com.apna.pgapp.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.apna.pgapp.R;
import com.apna.pgapp.adapters.BotChatAdapter;
import com.apna.pgapp.models.BotFAQ;
import com.apna.pgapp.models.ChatMessage;
import com.apna.pgapp.models.Room;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class BotChatActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private BotChatAdapter adapter;
    private List<ChatMessage> messageList;
    private EditText etMessage;
    private ImageView btnSend, btnBack;
    private LinearLayout quickReplyContainer;

    private FirebaseFirestore db;
    private String currentUserId;
    private static final String BOT_ID = "APNA_PG_BOT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bot_chat);

        initViews();
        setupChat();
        seedDataIfNeeded();
        setupQuickReplies();

        btnSend.setOnClickListener(v -> sendMessage());
        btnBack.setOnClickListener(v -> finish());

        // Welcome message
        showBotResponse("Hello! How can I help you today? Try asking about booking, payments, or search for rooms.");
    }

    private void initViews() {
        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);
        quickReplyContainer = findViewById(R.id.quickReplyContainer);

        db = FirebaseFirestore.getInstance();
        currentUserId = FirebaseAuth.getInstance().getUid();
    }

    private void setupChat() {
        messageList = new ArrayList<>();
        adapter = new BotChatAdapter(this, messageList);
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setAdapter(adapter);
    }

    private void setupQuickReplies() {
        String[] replies = {"How to book?", "Payment Methods", "Cancel/Refund", "Verification", "Show Rooms", "Help"};
        for (String reply : replies) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_quick_reply, quickReplyContainer, false);
            chip.setText(reply);
            chip.setOnClickListener(v -> {
                etMessage.setText(reply);
                sendMessage();
            });
            quickReplyContainer.addView(chip);
        }
    }

    private void sendMessage() {
        String msg = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(msg)) return;

        // Add user message
        ChatMessage userMsg = new ChatMessage();
        userMsg.setMessage(msg);
        userMsg.setSenderId(currentUserId != null ? currentUserId : "anonymous");
        userMsg.setTimestamp(System.currentTimeMillis());
        addMessage(userMsg);

        etMessage.setText("");
        processQuery(msg.toLowerCase());
    }

    private void addMessage(ChatMessage message) {
        messageList.add(message);
        adapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
    }

    private void showBotResponse(String response) {
        ChatMessage botMsg = new ChatMessage();
        botMsg.setMessage(response);
        botMsg.setSenderId(BOT_ID);
        botMsg.setTimestamp(System.currentTimeMillis());
        addMessage(botMsg);
    }

    private void processQuery(String query) {
        // 1. Check Search Intent
        if (query.contains("available") || query.contains("room in") || query.contains("under") ||
                query.contains("show rooms") || query.contains("find")) {
            handleSearchQuery(query);
            return;
        }

        // 2. Smart Response - Booking Process
        if (query.contains("how to book") || query.contains("booking process") ||
                query.contains("book a room") || query.contains("reserve")) {
            showBotResponse("To book a property:\n" +
                    "1. Find a property you like\n" +
                    "2. Click 'Contact Owner'\n" +
                    "3. Schedule a viewing\n" +
                    "4. Make payment\n" +
                    "5. Sign agreement\n\n" +
                    "Need help with any step?");
            return;
        }

        // 3. Smart Response - Payment Methods
        if (query.contains("payment") || query.contains("pay") ||
                query.contains("jazzcash") || query.contains("easypaisa")) {
            showBotResponse("We accept:\n" +
                    "• JazzCash\n" +
                    "• Easypaisa\n" +
                    "• Bank Transfer\n" +
                    "• Cash\n\n" +
                    "Which method would you prefer?");
            return;
        }

        // 4. Smart Response - Cancellation & Refund
        if (query.contains("cancel") || query.contains("refund")) {
            showBotResponse("Cancellation Policy:\n" +
                    "• Cancel 7+ days before: Full refund\n" +
                    "• Cancel 3-7 days: 50% refund\n" +
                    "• Cancel < 3 days: No refund\n\n" +
                    "Would you like to proceed with cancellation?");
            return;
        }

        // 5. Smart Response - Verification
        if (query.contains("verification") || query.contains("verify") ||
                query.contains("approve") || query.contains("cnic")) {
            showBotResponse("Verification usually takes 24-48 hours. " +
                    "You'll receive a notification once approved. " +
                    "Make sure your CNIC images are clear!");
            return;
        }

        // 6. Smart Response - Price / Pricing
        if (query.contains("price") || query.contains("rent") || query.contains("kitna")) {
            showBotResponse("Prices vary by location and amenities. " +
                    "Use the search filters to find rooms in your budget range.\n\n" +
                    "Tip: Try asking 'rooms under 20000' or 'rooms in Lahore'.");
            return;
        }

        // 7. Check FAQ Match from Firestore
        db.collection("BotFAQs").get().addOnSuccessListener(snapshots -> {
            try {
                boolean found = false;
                for (DocumentSnapshot doc : snapshots) {
                    BotFAQ faq = doc.toObject(BotFAQ.class);
                    if (faq != null && faq.getKeywords() != null) {
                        for (String key : faq.getKeywords()) {
                            if (query.contains(key.toLowerCase())) {
                                showBotResponse(faq.getAnswer());
                                found = true;
                                break;
                            }
                        }
                    }
                    if (found) break;
                }

                if (!found) {
                    showBotResponse("I'm here to help! You can ask me about:\n" +
                            "• Booking process\n" +
                            "• Payment methods\n" +
                            "• Verification status\n" +
                            "• Cancellation policy\n" +
                            "• Room search (e.g., 'rooms in Lahore under 15000')\n\n" +
                            "What would you like to know?");
                }
            } catch (Exception e) {
                showBotResponse("I'm having trouble processing that right now.");
                e.printStackTrace();
            }
        }).addOnFailureListener(e -> {
            showBotResponse("Oops! Something went wrong while connecting to my brain.");
        });
    }

    private void handleSearchQuery(String query) {
        // Basic logic to extract area and price
        // Example: "rooms in Johar Town under 20000"
        
        Query firestoreQuery = db.collection("Rooms")
                .whereEqualTo("availabilityStatus", "Available");

        // Simple extraction logic
        String targetArea = "";
        double targetPrice = -1;

        if (query.contains("under")) {
            String[] parts = query.split("under");
            if (parts.length > 1) {
                try {
                    String priceStr = parts[1].replaceAll("[^0-9]", "");
                    if (!priceStr.isEmpty()) {
                        targetPrice = Double.parseDouble(priceStr);
                    }
                } catch (Exception ignored) {}
            }
        }

        // Search for area keywords in query
        // Normally we'd need a list of areas, but for now we look for words after "in"
        if (query.contains("in ")) {
            int index = query.indexOf("in ") + 3;
            int endIndex = query.indexOf(" under");
            if (endIndex == -1) endIndex = query.length();
            if (endIndex > index) {
                targetArea = query.substring(index, endIndex).trim();
            }
        }

        final double finalPrice = targetPrice;
        final String finalArea = targetArea;

        firestoreQuery.get().addOnSuccessListener(snapshots -> {
            StringBuilder response = new StringBuilder();
            int count = 0;
            for (DocumentSnapshot doc : snapshots) {
                Room room = doc.toObject(Room.class);
                if (room != null) {
                    boolean matches = true;
                    if (!finalArea.isEmpty() && !room.getArea().toLowerCase().contains(finalArea.toLowerCase()) && !room.getCity().toLowerCase().contains(finalArea.toLowerCase())) {
                        matches = false;
                    }
                    if (finalPrice > 0 && room.getPricePerMonth() > finalPrice) {
                        matches = false;
                    }

                    if (matches) {
                        response.append("🏠 ").append(room.getTitle())
                                .append("\n📍 ").append(room.getArea()).append(", ").append(room.getCity())
                                .append("\n💰 Rs. ").append(room.getPricePerMonth()).append("\n\n");
                        count++;
                        if (count >= 3) break; // Limit to 3 matches
                    }
                }
            }

            if (count > 0) {
                showBotResponse("I found these rooms for you:\n\n" + response.toString());
            } else {
                showBotResponse("I couldn't find any rooms matching your search. Try broadening your criteria!");
            }
        });
    }

    private void seedDataIfNeeded() {
        db.collection("BotFAQs").get().addOnSuccessListener(snapshots -> {
            if (snapshots.isEmpty()) {
                seedFAQs();
            }
        });
    }

    private void seedFAQs() {
        List<BotFAQ> faqs = new ArrayList<>();
        faqs.add(new BotFAQ(Arrays.asList("book", "booking", "reserve", "how to book"), "Room details kholo, dates select karo, aur booking request submit kar do."));
        faqs.add(new BotFAQ(Arrays.asList("payment", "pay", "jazzcash", "easypaisa"), "JazzCash, EasyPaisa, aur bank transfer support karte hain. Sirf reference submit karo."));
        faqs.add(new BotFAQ(Arrays.asList("confirm", "confirmation", "approve booking"), "Owner pe depend karta hai. Approve hone pe notification aayegi."));
        faqs.add(new BotFAQ(Arrays.asList("cancel", "cancel booking", "refund"), "Confirmation se pehle cancel kar sakte ho. Refund owner policy pe depend karta hai."));
        faqs.add(new BotFAQ(Arrays.asList("area", "location", "where", "available areas"), "Multiple cities aur areas mein rooms hain. Filters se city/area search kar lo."));
        faqs.add(new BotFAQ(Arrays.asList("student", "students", "boys", "girls"), "Haan, students ke liye PG options hain – boys only aur girls only bhi."));
        faqs.add(new BotFAQ(Arrays.asList("facilities", "wifi", "ac", "meals"), "Facilities property pe depend – WiFi, AC, meals, laundry etc. Room details check karo."));
        faqs.add(new BotFAQ(Arrays.asList("contact", "owner", "message owner"), "Room details mein in-app chat se direct owner se baat kar sakte ho."));
        faqs.add(new BotFAQ(Arrays.asList("advance", "security", "deposit"), "Advance ya security deposit owner pe depend karta hai."));
        faqs.add(new BotFAQ(Arrays.asList("available", "availability", "vacant"), "Har listing pe availability dikhti hai. Booked rooms marked hote hain."));
        faqs.add(new BotFAQ(Arrays.asList("reviews", "rating", "feedback"), "Stay ke baad tenants review/rate kar sakte hain. Better choice ke liye helpful."));
        faqs.add(new BotFAQ(Arrays.asList("verified", "owner verification", "trusted"), "Owners admin verify karta hai listings publish se pehle – safety ke liye."));
        faqs.add(new BotFAQ(Arrays.asList("multiple", "many bookings", "book more"), "Multiple rooms request kar sakte ho, availability aur owner approval pe depend."));
        faqs.add(new BotFAQ(Arrays.asList("change dates", "modify booking", "edit booking"), "Confirmation se pehle chat se owner se dates change karwa sakte ho."));
        faqs.add(new BotFAQ(Arrays.asList("help", "support", "problem", "issue"), "Koi issue ho toh app se support contact karo ya owner se baat karo."));

        for (BotFAQ faq : faqs) {
            db.collection("BotFAQs").add(faq);
        }
    }
}
