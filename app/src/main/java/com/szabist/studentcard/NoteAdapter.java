package com.szabist.studentcard;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter for SQLite StudentNote records with Edit, Delete, and Sync status badge.
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface NoteListener {
        void onEditNote(StudentNote note);
        void onDeleteNote(StudentNote note);
    }

    private final List<StudentNote> notes;
    private final NoteListener listener;

    public NoteAdapter(List<StudentNote> notes, NoteListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        StudentNote note = notes.get(position);
        holder.tvTitle.setText(note.getTitle());
        holder.tvContent.setText(note.getContent());
        holder.tvUpdated.setText("Updated: " + note.getUpdatedAt()
                + (note.getRemoteId() > 0 ? " • Cloud #" + note.getRemoteId() : ""));

        String status = note.getSyncStatus();
        holder.tvBadge.setText(status);
        if (StudentNote.STATUS_SYNCED.equals(status)) {
            holder.tvBadge.setTextColor(Color.parseColor("#10B981"));
        } else {
            holder.tvBadge.setTextColor(Color.parseColor("#D97706"));
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditNote(note));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteNote(note));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvContent, tvUpdated, tvBadge;
        final Button btnEdit, btnDelete;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
            tvUpdated = itemView.findViewById(R.id.tvNoteUpdated);
            tvBadge = itemView.findViewById(R.id.tvNoteSyncBadge);
            btnEdit = itemView.findViewById(R.id.btnEditNote);
            btnDelete = itemView.findViewById(R.id.btnDeleteNote);
        }
    }
}
