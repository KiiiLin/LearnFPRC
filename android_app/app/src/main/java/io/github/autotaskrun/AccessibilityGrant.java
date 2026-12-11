package io.github.autotaskrun;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.os.Bundle;
import android.widget.Toast;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;

final class AccessibilityGrant {
    private AccessibilityGrant() {}

    static boolean enabled(Context context) {
        if (AutoService.instance != null) return true;
        ComponentName expected = new ComponentName(context, AutoService.class);
        try {
            if (Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 0) != 1) return false;
            String services = Settings.Secure.getString(context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (services != null) {
                for (String service : services.split(":")) {
                    if (expected.equals(ComponentName.unflattenFromString(service))) return true;
                }
            }
        } catch (SecurityException ignored) {
            // Consult the system's list if a vendor restricts the settings read.
        }
        AccessibilityManager manager = context.getSystemService(AccessibilityManager.class);
        if (manager != null) {
            for (AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(
                    AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
                if (info.getResolveInfo() != null && info.getResolveInfo().serviceInfo != null) {
                    android.content.pm.ServiceInfo service = info.getResolveInfo().serviceInfo;
                    if (expected.equals(new ComponentName(service.packageName, service.name))) return true;
                }
            }
        }
        return false;
    }

    static void openAccessibilitySettingsDirect(Context context) {
        String key = new ComponentName(context, AutoService.class).flattenToString();
        Bundle args = new Bundle();
        args.putString(":settings:fragment_args_key", key);
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                .putExtra(":settings:fragment_args_key", key)
                .putExtra(":settings:show_fragment_args", args)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            Toast.makeText(context, "请在系统设置的无障碍页面开启每日学习助手", Toast.LENGTH_LONG).show();
        }
    }
}
