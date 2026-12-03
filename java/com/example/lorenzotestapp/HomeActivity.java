package com.example.lorenzotestapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private final List<Message> messageList = new ArrayList<>();
    private List<ChatStore.Conversation> conversations = new ArrayList<>();
    private MessageAdapter adapter;

    @Override
    protected void onResume() {
        super.onResume();
        refreshConversations();
    }

    /** Reloads the saved conversations (newest first) every time this screen is shown. */
    private void refreshConversations() {
        conversations = ChatStore.conversations(this);
        messageList.clear();
        for (ChatStore.Conversation c : conversations) {
            String text = c.last != null ? (c.last.mine ? "You: " : "") + c.last.text : "";
            String date = c.last != null ? c.last.time : "";
            messageList.add(new Message(c.name, text, date));
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView studentIdTextView = findViewById(R.id.student_id_textView);
        ListView listViewMessages = findViewById(R.id.listViewMessages);

        Intent intent = getIntent();
        String studentId;

        if (intent != null && intent.hasExtra("STUDENT_ID")) {
            String extraId = intent.getStringExtra("STUDENT_ID");
            if (extraId != null && !extraId.trim().isEmpty()) {
                studentId = extraId;
            } else {
                studentId = "245688";
            }
        } else {
            studentId = "245688";
        }

        studentIdTextView.setText(studentId);

        String studentName = intent != null ? intent.getStringExtra("STUDENT_NAME") : null;
        TextView welcomeTextView = findViewById(R.id.welcome_textView);
        welcomeTextView.setText("Welcome, " + (studentName != null ? studentName : "Lorenzo"));

        adapter = new MessageAdapter(this, messageList);
        listViewMessages.setAdapter(adapter);

        // Tap a conversation to open the chat history with that classmate
        listViewMessages.setOnItemClickListener((parent, view, position, id) -> {
            ChatStore.Conversation c = conversations.get(position);
            Intent chat = new Intent(HomeActivity.this, ChatActivity.class);
            chat.putExtra("CONTACT_NAME", c.name);
            chat.putExtra("CONTACT_KEY", c.key);
            startActivity(chat);
        });

        findViewById(R.id.buttonNewMessage).setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ContactsActivity.class)));
    }
}