package com.szabist.studentcard;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

/**
 * Optional Local Notifications screen demonstrating reusable NotificationHelper and Android 13+ permission handling.
 */
public class NotificationsActivity extends AppCompatActivity {

    private TextView tvPermissionStatus;
    private TextInputEditText etTitle, etMessage;
    private int notifCounter = 100;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                updatePermissionStatus();
                Toast.makeText(this,
                        granted ? "Notification permission granted" : "Notification permission denied",
                        Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        Toolbar toolbar = findViewById(R.id.toolbarNotifications);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        NotificationHelper.ensureChannels(this);

        tvPermissionStatus = findViewById(R.id.tvNotifPermissionStatus);
        etTitle = findViewById(R.id.etNotifTitle);
        etMessage = findViewById(R.id.etNotifMessage);

        Button btnTrigger = findViewById(R.id.btnTriggerNotif);
        Button btnRequest = findViewById(R.id.btnRequestNotifPerm);

        updatePermissionStatus();

        btnRequest.setOnClickListener(v -> requestPermissionIfNeeded());
        btnTrigger.setOnClickListener(v -> {
            if (!NotificationHelper.hasNotificationPermission(this)) {
                requestPermissionIfNeeded();
                return;
            }
            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "SZABIST Alert";
            String msg = etMessage.getText() != null ? etMessage.getText().toString().trim() : "Student Portal notification.";
            boolean shown = NotificationHelper.showNotification(
                    this,
                    NotificationHelper.CHANNEL_GENERAL,
                    notifCounter++,
                    title.isEmpty() ? "SZABIST Alert" : title,
                    msg.isEmpty() ? "Student Portal notification." : msg
            );
            Toast.makeText(this, shown ? "Notification sent!" : "Check notification settings/permission", Toast.LENGTH_SHORT).show();
        });
    }

    private void requestPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            Toast.makeText(this, "Notification permission not required below Android 13", Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePermissionStatus() {
        boolean granted = NotificationHelper.hasNotificationPermission(this);
        tvPermissionStatus.setText("Permission Status: " + (granted ? "GRANTED" : "NOT GRANTED"));
    }
}
