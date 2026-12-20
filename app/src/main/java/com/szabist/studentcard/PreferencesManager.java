package com.szabist.studentcard;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Manages SharedPreferences for user settings, theme mode, session state (no plain-text passwords),
 * and cloud synchronization metadata.
 */
public class PreferencesManager {

    private static final String PREFS_NAME = "szabist_student_prefs";

    private static final String KEY_DISPLAY_NAME = "display_name";
    private static final String KEY_CAMPUS = "preferred_campus";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_AUTO_SYNC = "auto_sync_enabled";
    private static final String KEY_SIMULATE_OFFLINE = "simulate_offline";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";

    private static final String KEY_SESSION_ACTIVE = "session_active";
    private static final String KEY_SESSION_TOKEN = "session_token";
    private static final String KEY_SESSION_REG_NO = "session_reg_no";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";
    private static final String KEY_LAST_SYNC_STATUS = "last_sync_status";

    public static final String THEME_DARK = "dark";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_SYSTEM = "system";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getDisplayName() {
        return prefs.getString(KEY_DISPLAY_NAME, IdCardFragment.STUDENT_NAME);
    }

    public void setDisplayName(String name) {
        prefs.edit().putString(KEY_DISPLAY_NAME, name).apply();
    }

    public String getPreferredCampus() {
        return prefs.getString(KEY_CAMPUS, "Islamabad Campus");
    }

    public void setPreferredCampus(String campus) {
        prefs.edit().putString(KEY_CAMPUS, campus).apply();
    }

    public String getThemeMode() {
        return prefs.getString(KEY_THEME_MODE, THEME_DARK);
    }

    public void setThemeMode(String mode) {
        prefs.edit().putString(KEY_THEME_MODE, mode).apply();
        applyTheme(mode);
    }

    public static void applyTheme(String mode) {
        if (THEME_LIGHT.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (THEME_DARK.equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public boolean isAutoSyncEnabled() {
        return prefs.getBoolean(KEY_AUTO_SYNC, true);
    }

    public void setAutoSyncEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_SYNC, enabled).apply();
    }

    public boolean isSimulateOffline() {
        return prefs.getBoolean(KEY_SIMULATE_OFFLINE, false);
    }

    public void setSimulateOffline(boolean offline) {
        prefs.edit().putBoolean(KEY_SIMULATE_OFFLINE, offline).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    /**
     * Saves an authenticated session using a one-way SHA-256 session token (never stores plain-text passwords).
     */
    public void saveSession(String regNo) {
        String raw = regNo + ":" + System.currentTimeMillis();
        String token = sha256(raw).substring(0, 16);
        prefs.edit()
                .putBoolean(KEY_SESSION_ACTIVE, true)
                .putString(KEY_SESSION_REG_NO, regNo)
                .putString(KEY_SESSION_TOKEN, token)
                .apply();
    }

    public void ensureDefaultSession() {
        if (!isSessionActive()) {
            saveSession(IdCardFragment.REG_NO);
        }
    }

    public boolean isSessionActive() {
        return prefs.getBoolean(KEY_SESSION_ACTIVE, false);
    }

    public String getSessionRegNo() {
        return prefs.getString(KEY_SESSION_REG_NO, IdCardFragment.REG_NO);
    }

    public String getSessionToken() {
        return prefs.getString(KEY_SESSION_TOKEN, "N/A");
    }

    public void clearSession() {
        prefs.edit()
                .putBoolean(KEY_SESSION_ACTIVE, false)
                .remove(KEY_SESSION_TOKEN)
                .apply();
    }

    public void recordSyncResult(String status) {
        String time = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(new Date());
        prefs.edit()
                .putString(KEY_LAST_SYNC_TIME, time)
                .putString(KEY_LAST_SYNC_STATUS, status)
                .apply();
    }

    public String getLastSyncTime() {
        return prefs.getString(KEY_LAST_SYNC_TIME, "Never");
    }

    public String getLastSyncStatus() {
        return prefs.getString(KEY_LAST_SYNC_STATUS, "Not synced yet");
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(input.hashCode());
        }
    }
}
