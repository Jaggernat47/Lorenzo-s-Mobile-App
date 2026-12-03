package com.example.lorenzotestapp;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Messenger-style bubbles: your messages on the right (blue), the other person's on the left (grey). */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private final List<ChatStore.Entry> entries = new ArrayList<>();
    public void setAll(List<ChatStore.Entry> list) {
        entries.clear();
        entries.addAll(list);
        notifyDataSetChanged();
    }

    public void add(ChatStore.Entry entry) {
        entries.add(entry);
        notifyItemInserted(entries.size() - 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ChatStore.Entry e = entries.get(position);
        boolean mine = e.mine;

        h.bubble.setText(e.text);
        h.time.setText(e.time);
        h.time.setVisibility(e.time == null || e.time.isEmpty() ? View.GONE : View.VISIBLE);

        int gravity = mine ? Gravity.END : Gravity.START;
        ((LinearLayout.LayoutParams) h.bubble.getLayoutParams()).gravity = gravity;
        ((LinearLayout.LayoutParams) h.time.getLayoutParams()).gravity = gravity;

        h.bubble.setBackgroundResource(mine ? R.drawable.bg_bubble_me : R.drawable.bg_bubble_other);
        h.bubble.setTextColor(mine ? Color.WHITE : Color.parseColor("#111111"));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView bubble;
        final TextView time;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            bubble = itemView.findViewById(R.id.textBubble);
            time = itemView.findViewById(R.id.textTime);
        }
    }
}
