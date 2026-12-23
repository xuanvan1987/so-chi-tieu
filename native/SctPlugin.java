package com.example.sochitieu;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import androidx.core.app.NotificationManagerCompat;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.util.TreeSet;
import org.json.JSONArray;
import org.json.JSONObject;

@CapacitorPlugin(name = "SctNative")
public class SctPlugin extends Plugin {
    private SharedPreferences sp() { return getContext().getSharedPreferences("sct", 0); }

    private void launch(Intent i) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(i);
    }

    @PluginMethod
    public void saveSettings(PluginCall c) {
        sp().edit().putString("json", c.getString("json", "{}")).apply();
        c.resolve();
    }

    @PluginMethod
    public void isNotificationAccessGranted(PluginCall c) {
        JSObject r = new JSObject();
        r.put("granted", NotificationManagerCompat.getEnabledListenerPackages(getContext())
                .contains(getContext().getPackageName()));
        c.resolve(r);
    }

    @PluginMethod
    public void openNotificationAccess(PluginCall c) {
        launch(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        c.resolve();
    }

    @PluginMethod
    public void requestIgnoreBattery(PluginCall c) {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getContext().getPackageName()));
            launch(i);
        } catch (Exception e) {
            launch(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        }
        c.resolve();
    }

    @PluginMethod
    public void getInstalledApps(PluginCall c) {
        PackageManager pm = getContext().getPackageManager();
        TreeSet<String> names = new TreeSet<>();
        for (ApplicationInfo a : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(a.packageName) != null)
                names.add(pm.getApplicationLabel(a).toString());
        }
        JSArray arr = new JSArray();
        for (String n : names) arr.put(n);
        JSObject r = new JSObject();
        r.put("apps", arr);
        c.resolve(r);
    }

    @PluginMethod
    public void getTransactions(PluginCall c) {
        try {
            JSObject r = new JSObject();
            r.put("items", new JSONArray(sp().getString("tx", "[]")));
            c.resolve(r);
        } catch (Exception e) { c.reject("tx"); }
    }

    @PluginMethod
    public void clearTransactions(PluginCall c) {
        sp().edit().remove("tx").apply();
        c.resolve();
    }

    @PluginMethod
    public void speak(PluginCall c) {
        try {
            JSONObject s = new JSONObject(sp().getString("json", "{}"));
            Speaker.speak(getContext(), s, c.getString("text", ""));
            c.resolve();
        } catch (Exception e) { c.reject("speak"); }
    }

    @PluginMethod
    public void openTtsSettings(PluginCall c) {
        try {
            launch(new Intent("com.android.settings.TTS_SETTINGS"));
        } catch (Exception e) {
            try { launch(new Intent(Settings.ACTION_SETTINGS)); } catch (Exception e2) {}
        }
        c.resolve();
    }

    @PluginMethod
    public void openAppSettings(PluginCall c) {
        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        i.setData(Uri.parse("package:" + getContext().getPackageName()));
        launch(i);
        c.resolve();
    }

    @PluginMethod
    public void openSoundSettings(PluginCall c) {
        launch(new Intent(Settings.ACTION_SOUND_SETTINGS));
        c.resolve();
    }

    @PluginMethod
    public void openAppNotificationSettings(PluginCall c) {
        Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
        i.putExtra(Settings.EXTRA_APP_PACKAGE, getContext().getPackageName());
        launch(i);
        c.resolve();
    }

    @PluginMethod
    public void openDndAccess(PluginCall c) {
        launch(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        c.resolve();
    }

    @PluginMethod
    public void getBankApps(PluginCall c) {
        PackageManager pm = getContext().getPackageManager();
        TreeSet<String> names = new TreeSet<>();
        for (ApplicationInfo a : pm.getInstalledApplications(0)) {
            if (a.packageName.equals(getContext().getPackageName())) continue;
            if (pm.getLaunchIntentForPackage(a.packageName) == null) continue;
            String label = pm.getApplicationLabel(a).toString();
            if (BankDetector.isBank(a.packageName, label)) names.add(label);
        }
        JSArray arr = new JSArray();
        for (String n : names) arr.put(n);
        JSObject r = new JSObject();
        r.put("apps", arr);
        c.resolve(r);
    }
}
