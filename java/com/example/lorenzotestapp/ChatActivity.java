package com.example.lorenzotestapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private static final long POLL_MS = 3000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private ChatAdapter adapter;
    private RecyclerView recycler;

    private String contactId;
    private String contactName;
    private boolean loading = false;
    private boolean refreshAgain = false;
    private boolean warned = false;

    // Checks the server for new messages every few seconds while the chat is open
    private final Runnable poll = new Runnable() {
        @Override
        public void run() {
            refresh();
            handler.postDelayed(this, POLL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat);

        // Keep the input bar above the keyboard and the system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return insets;
        });

        String extraName = getIntent().getStringExtra("CONTACT_NAME");
        contactName = (extraName == null || extraName.isEmpty()) ? "Unknown" : extraName;
        String extraKey = getIntent().getStringExtra("CONTACT_KEY");
        contactId = (extraKey == null || extraKey.isEmpty()) ? contactName : extraKey;

        TextView toTextView = findViewById(R.id.textTo);
        EditText messageInput = findViewById(R.id.editMessage);
        Button sendButton = findViewById(R.id.buttonSend);
        recycler = findViewById(R.id.recyclerChat);

        toTextView.setText("To: " + contactName);

        // Newest message at the bottom, like Messenger
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recycler.setLayoutManager(layoutManager);

        adapter = new ChatAdapter();
        recycler.setAdapter(adapter);

        // Show the saved copy right away, then update from the server
        List<ChatStore.Entry> cached = ChatStore.load(this, contactId);
        adapter.setAll(cached);
        if (!cached.isEmpty()) recycler.scrollToPosition(cached.size() - 1);

        sendButton.setOnClickListener(v -> {
            String text = messageInput.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(ChatActivity.this, "Type a message first", Toast.LENGTH_SHORT).show();
                return;
            }
            sendButton.setEnabled(false);
            // GET http://messenger.uep.edu.ph/sendmessage?from=..&to=..&message=..
            ApiClient.get().sendMessage(Session.MY_ID, contactId, text).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    sendButton.setEnabled(true);
                    if (response.isSuccessful()) {
                        messageInput.setText("");
                        refresh();
                    } else {
                        Toast.makeText(ChatActivity.this, "Message not sent (server error " + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    sendButton.setEnabled(true);
                    Toast.makeText(ChatActivity.this, "Message not sent. Are you on the school wifi?", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(poll);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(poll);
    }

    /** Loads both directions of the conversation (me to them, them to me) and merges them. */
    private void refresh() {
        if (loading) {
            refreshAgain = true;
            return;
        }
        loading = true;

        final List<ServerMessage> all = new ArrayList<>();
        final int[] pending = {2};
        final boolean[] failed = {false};

        Callback<List<ServerMessage>> callback = new Callback<List<ServerMessage>>() {
            @Override
            public void onResponse(@NonNull Call<List<ServerMessage>> call, @NonNull Response<List<ServerMessage>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    all.addAll(response.body());
                } else {
                    failed[0] = true;
                }
                finished();
            }

            @Override
            public void onFailure(@NonNull Call<List<ServerMessage>> call, @NonNull Throwable t) {
                failed[0] = true;
                finished();
            }

            private void finished() {
                pending[0]--;
                if (pending[0] > 0) return;
                loading = false;
                if (failed[0]) {
                    if (!warned) {
                        warned = true;
                        Toast.makeText(ChatActivity.this, "Can't reach the school server. Are you on the school wifi?", Toast.LENGTH_LONG).show();
                    }
                } else {
                    warned = false;
                    show(all);
                }
                if (refreshAgain) {
                    refreshAgain = false;
                    refresh();
                }
            }
        };

        ApiClient.get().getMessages(Session.MY_ID, contactId).enqueue(callback);
        ApiClient.get().getMessages(contactId, Session.MY_ID).enqueue(callback);
    }

    private void show(List<ServerMessage> all) {
        Collections.sort(all, (a, b) -> Long.compare(a.MessageId, b.MessageId));

        List<ChatStore.Entry> entries = new ArrayList<>();
        for (ServerMessage m : all) {
            boolean mine = Session.MY_ID.equals(m.From);
            entries.add(new ChatStore.Entry(mine, mine ? Session.MY_NAME : contactName,
                    m.Content == null ? "" : m.Content, niceTime(m.TimeStamp)));
        }

        int before = adapter.getItemCount();
        adapter.setAll(entries);
        ChatStore.save(this, contactId, contactName, entries);
        if (entries.size() > before) recycler.scrollToPosition(entries.size() - 1);
    }

    /** The server currently sends 0001-01-01 for every message, so hide it until it sends real times. */
    private static String niceTime(String ts) {
        if (ts == null || ts.isEmpty() || ts.startsWith("0001")) return "";
        return ts.replace('T', ' ');
    }
}
