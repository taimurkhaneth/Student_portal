package com.szabist.studentcard;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Synchronizes local SQLite StudentNotes with the cloud REST API,
 * preventing duplicate records via remote_id matching and handling offline states.
 */
public class SyncManager {

    public interface SyncCallback {
        void onSyncStarted();
        void onSyncComplete(String summary, int pushedCount, int pulledCount);
        void onSyncError(String errorMessage);
    }

    private final Context context;
    private final StudentDbHelper dbHelper;
    private final ApiService apiService;
    private final PreferencesManager prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public SyncManager(Context context) {
        this.context = context.getApplicationContext();
        this.dbHelper = new StudentDbHelper(this.context);
        this.apiService = new ApiService();
        this.prefs = new PreferencesManager(this.context);
    }

    public void synchronizeNow(SyncCallback callback) {
        mainHandler.post(callback::onSyncStarted);

        if (!NetworkUtils.isOnline(context)) {
            String msg = "Offline: Pending changes saved locally in SQLite.";
            prefs.recordSyncResult(msg);
            mainHandler.post(() -> callback.onSyncError(msg));
            return;
        }

        executor.execute(() -> {
            try {
                int pushed = 0;
                List<StudentNote> pending = dbHelper.getPendingSyncNotes();
                for (StudentNote note : pending) {
                    String status = note.getSyncStatus();
                    if (StudentNote.STATUS_PENDING_CREATE.equals(status)) {
                        long remoteId = apiService.pushCreateSync(note.getTitle(), note.getContent());
                        dbHelper.markNoteSynced(note.getId(), remoteId);
                        pushed++;
                    } else if (StudentNote.STATUS_PENDING_UPDATE.equals(status)) {
                        apiService.pushUpdateSync(note.getRemoteId(), note.getTitle(), note.getContent());
                        dbHelper.markNoteSynced(note.getId(), note.getRemoteId());
                        pushed++;
                    } else if (StudentNote.STATUS_PENDING_DELETE.equals(status)) {
                        apiService.pushDeleteSync(note.getRemoteId());
                        dbHelper.deleteNotePermanently(note.getId());
                        pushed++;
                    }
                }

                // Fetch latest cloud records and upsert without duplicates
                List<ApiNotice> cloudNotes = apiService.fetchNoticesSync(3);
                int pulled = 0;
                for (ApiNotice notice : cloudNotes) {
                    dbHelper.upsertCloudNote(notice.getId(), notice.getTitle(), notice.getBody());
                    pulled++;
                }

                String summary = "Synced (" + pushed + " pushed, " + pulled + " cloud checked)";
                prefs.recordSyncResult(summary);

                NotificationHelper.showNotification(
                        context,
                        NotificationHelper.CHANNEL_SYNC,
                        2001,
                        "Cloud Sync Complete",
                        summary
                );

                final int fPushed = pushed;
                final int fPulled = pulled;
                mainHandler.post(() -> callback.onSyncComplete(summary, fPushed, fPulled));
            } catch (Exception e) {
                String err = "Sync failed: " + e.getMessage();
                prefs.recordSyncResult(err);
                mainHandler.post(() -> callback.onSyncError(err));
            }
        });
    }
}
