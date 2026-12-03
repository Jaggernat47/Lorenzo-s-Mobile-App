package com.example.lorenzotestapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContactsActivity extends AppCompatActivity implements OnItemClickListener {

    RecyclerView contactList;
    List<Contact> contacts;
    ContactListRecyclerViewAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contacts);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        contactList = findViewById(R.id.recycleViewContacts);
        contactList.setLayoutManager(new LinearLayoutManager(getApplicationContext()));

        adapter = new ContactListRecyclerViewAdapter(this);
        contactList.setAdapter(adapter);

        getContacts();
    }

    private void getContacts() {
        // GET http://messenger.uep.edu.ph/getContacts?studentId=<my id>
        ApiClient.get().getContacts(Session.MY_ID).enqueue(new Callback<List<Contact>>() {
            @Override
            public void onResponse(@NonNull Call<List<Contact>> call, @NonNull Response<List<Contact>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    contacts = response.body();
                    adapter.contacts = contacts;
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(ContactsActivity.this, "Failed to load contacts", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Contact>> call, @NonNull Throwable t) {
                Toast.makeText(ContactsActivity.this,
                        "Can't reach the school server. Are you on the school wifi?", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onItemClick(Contact contact) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("CONTACT_NAME", contact.Name);
        intent.putExtra("CONTACT_KEY", contact.StudentID);
        startActivity(intent);
    }
}
