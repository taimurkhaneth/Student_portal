package com.szabist.studentcard;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/**
 * Reusable helper for creating notification channels and displaying instant local notifications.
 */
public final class NotificationHelper {

    public static final String CHANNEL_GENERAL = "szabist_alerts";
    public static final String CHANNEL_SYNC = "szabist_sync";

    private NotificationHelper() {
    }

    public static void ensureChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;

            NotificationChannel general = new NotificationChannel(
                    CHANNEL_GENERAL,
                    "SZABIST Student Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            general.setDescription("Important student portal and campus alerts");

            NotificationChannel sync = new NotificationChannel(
                    CHANNEL_SYNC,
                    "Cloud Synchronization",
                    NotificationManager.IMPORTANCE_LOW
            );
            sync.setDescription("Status updates for offline-to-cloud data synchronization");

            manager.createNotificationChannel(general);
            manager.createNotificationChannel(sync);
        }
    }

    public static boolean hasNotificationPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    /**
     * Reusable function to display a local notification from any module in the app.
     */
    public static boolean showNotification(Context context, String channelId, int notificationId,
                                           String title, String message) {
        PreferencesManager prefs = new PreferencesManager(context);
        if (!prefs.isNotificationsEnabled() || !hasNotificationPermission(context)) {
            return false;
        }
        ensureChannels(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_verified)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
        return true;
    }
}
