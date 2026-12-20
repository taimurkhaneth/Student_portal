package com.szabist.studentcard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates SharedPreferences, SQLite CRUD, and Offline-to-Cloud Synchronization.
 */
public class OfflineSyncActivity extends AppCompatActivity implements NoteAdapter.NoteListener {

    private PreferencesManager prefs;
    private StudentDbHelper dbHelper;
    private SyncManager syncManager;

    private TextView tvSessionSummary, tvSyncStatus, tvEmptyNotes;
    private TextInputEditText etDisplayName;
    private SwitchMaterial switchLightTheme, switchOfflineMode;
    private ProgressBar progressSync;

    private final List<StudentNote> noteList = new ArrayList<>();
    private NoteAdapter noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_sync);

        Toolbar toolbar = findViewById(R.id.toolbarOffline);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        prefs = new PreferencesManager(this);
        prefs.ensureDefaultSession();
        dbHelper = new StudentDbHelper(this);
        syncManager = new SyncManager(this);

        tvSessionSummary = findViewById(R.id.tvSessionSummary);
        tvSyncStatus = findViewById(R.id.tvSyncStatus);
        tvEmptyNotes = findViewById(R.id.tvEmptyNotes);
        etDisplayName = findViewById(R.id.etDisplayName);
        switchLightTheme = findViewById(R.id.switchLightTheme);
        switchOfflineMode = findViewById(R.id.switchOfflineMode);
        progressSync = findViewById(R.id.progressSync);

        Button btnSavePrefs = findViewById(R.id.btnSavePrefs);
        Button btnSyncNow = findViewById(R.id.btnSyncNow);
        Button btnAddNote = findViewById(R.id.btnAddNote);

        RecyclerView recyclerNotes = findViewById(R.id.recyclerNotes);
        recyclerNotes.setLayoutManager(new LinearLayoutManager(this));
        noteAdapter = new NoteAdapter(noteList, this);
        recyclerNotes.setAdapter(noteAdapter);

        loadPreferencesUi();
        loadNotes();

        btnSavePrefs.setOnClickListener(v -> savePreferences());
        btnSyncNow.setOnClickListener(v -> triggerSync());
        btnAddNote.setOnClickListener(v -> showNoteDialog(null));
    }

    private void loadPreferencesUi() {
        etDisplayName.setText(prefs.getDisplayName());
        switchLightTheme.setChecked(PreferencesManager.THEME_LIGHT.equals(prefs.getThemeMode()));
        switchOfflineMode.setChecked(prefs.isSimulateOffline());

        tvSessionSummary.setText("Session Active • Reg: " + prefs.getSessionRegNo()
                + " • Token: " + prefs.getSessionToken() + " (Hashed)");

        updateSyncBanner();
    }

    private void savePreferences() {
        String name = etDisplayName.getText() != null ? etDisplayName.getText().toString().trim() : "";
        if (!name.isEmpty()) {
            prefs.setDisplayName(name);
        }
        prefs.setSimulateOffline(switchOfflineMode.isChecked());
        String targetTheme = switchLightTheme.isChecked()
                ? PreferencesManager.THEME_LIGHT
                : PreferencesManager.THEME_DARK;
        prefs.setThemeMode(targetTheme);

        updateSyncBanner();
        Toast.makeText(this, "Preferences saved to SharedPreferences", Toast.LENGTH_SHORT).show();
    }

    private void updateSyncBanner() {
        boolean online = NetworkUtils.isOnline(this);
        int pending = dbHelper.getPendingSyncNotes().size();
        tvSyncStatus.setText("Network: " + (online ? "ONLINE" : "OFFLINE")
                + " • Pending Queue: " + pending
                + "\nLast Sync: " + prefs.getLastSyncTime() + " (" + prefs.getLastSyncStatus() + ")");
    }

    private void loadNotes() {
        noteList.clear();
        noteList.addAll(dbHelper.getAllVisibleNotes());
        noteAdapter.notifyDataSetChanged();
        tvEmptyNotes.setVisibility(noteList.isEmpty() ? View.VISIBLE : View.GONE);
        updateSyncBanner();
    }

    private void showNoteDialog(StudentNote existing) {
        View dialogView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, null);
        // Build clean two-field dialog
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Note Title");
        EditText etBody = new EditText(this);
        etBody.setHint("Note Content");

        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etBody.setText(existing.getContent());
        }
        layout.addView(etTitle);
        layout.addView(etBody);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Create Local Note" : "Update Local Note")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String body = etBody.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        dbHelper.insertNote(title, body, StudentNote.STATUS_PENDING_CREATE);
                        Toast.makeText(this, "Saved locally (PENDING_CREATE)", Toast.LENGTH_SHORT).show();
                    } else {
                        String nextStatus = existing.getRemoteId() > 0
                                ? StudentNote.STATUS_PENDING_UPDATE
                                : StudentNote.STATUS_PENDING_CREATE;
                        dbHelper.updateNote(existing.getId(), title, body, nextStatus);
                        Toast.makeText(this, "Updated locally (" + nextStatus + ")", Toast.LENGTH_SHORT).show();
                    }
                    loadNotes();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditNote(StudentNote note) {
        showNoteDialog(note);
    }

    @Override
    public void onDeleteNote(StudentNote note) {
        if (note.getRemoteId() > 0) {
            dbHelper.markNotePendingDelete(note.getId());
            Toast.makeText(this, "Queued for cloud delete", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.deleteNotePermanently(note.getId());
            Toast.makeText(this, "Deleted local note", Toast.LENGTH_SHORT).show();
        }
        loadNotes();
    }

    private void triggerSync() {
        syncManager.synchronizeNow(new SyncManager.SyncCallback() {
            @Override
            public void onSyncStarted() {
                progressSync.setVisibility(View.VISIBLE);
                tvSyncStatus.setText("Syncing pending SQLite records with cloud...");
            }

            @Override
            public void onSyncComplete(String summary, int pushedCount, int pulledCount) {
                progressSync.setVisibility(View.GONE);
                loadNotes();
                Toast.makeText(OfflineSyncActivity.this, summary, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSyncError(String errorMessage) {
                progressSync.setVisibility(View.GONE);
                updateSyncBanner();
                Toast.makeText(OfflineSyncActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
