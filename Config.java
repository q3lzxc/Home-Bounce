package com.wobble.homebounce;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import de.robv.android.xposed.XposedBridge;

final class Config {
    static final String ACTION = "com.wobble.homebounce.SETTINGS";
    static volatile boolean dirty;
    static long lastFetch;
    private static SharedPreferences local;
    static volatile Bundle remote;

    class Fetch extends Thread {
        private final Context ctx;

        Fetch(Context context) {
            this.ctx = context;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                Bundle call = this.ctx.getContentResolver().call(Uri.parse("content://com.wobble.homebounce.cfg"), "get", (String) null, (Bundle) null);
                if (call != null) {
                    Config.remote = call;
                    Config.dirty = true;
                }
            } catch (Throwable th) {
                XposedBridge.log(th);
            }
        }
    }

    private static boolean has(String str) {
        Bundle bundle = remote;
        if (bundle == null) {
            return false;
        }
        return bundle.containsKey(str);
    }

    static void push(Bundle bundle) {
        Bundle bundle2 = new Bundle();
        Bundle bundle3 = remote;
        if (bundle3 != null) {
            bundle2.putAll(bundle3);
        }
        bundle2.putAll(bundle);
        remote = bundle2;
        dirty = true;
    }

    static void refresh(Context context) {
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - lastFetch < 300) {
            return;
        }
        lastFetch = currentTimeMillis;
        Context applicationContext = context.getApplicationContext();
        if (applicationContext == null) {
            applicationContext = context;
        }
        new Fetch(applicationContext).start();
    }

    Config() {
    }

    static void attach(Context context) {
        if (local == null) {
            local = context.getSharedPreferences("homebounce_cfg", 0);
            BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context2, Intent intent) {
                    Bundle extras = intent.getExtras();
                    if (extras != null) {
                        SharedPreferences.Editor edit = Config.local.edit();
                        for (String str : extras.keySet()) {
                            Object obj = extras.get(str);
                            if (obj instanceof Integer) {
                                edit.putInt(str, Math.max(0, Math.min(100, ((Integer) obj).intValue())));
                            } else if (obj instanceof Boolean) {
                                edit.putBoolean(str, ((Boolean) obj).booleanValue());
                            } else if (obj instanceof String) {
                                edit.putString(str, (String) obj);
                            }
                        }
                        edit.apply();
                        Config.push(extras);
                        XposedBridge.log("HomeBounce: ayarlar alindi");
                    }
                }
            };
            IntentFilter intentFilter = new IntentFilter(ACTION);
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, Integer.TYPE).invoke(context, broadcastReceiver, intentFilter, 2);
                    return;
                } catch (Throwable th) {
                    XposedBridge.log(th);
                    return;
                }
            }
            context.registerReceiver(broadcastReceiver, intentFilter);
        }
    }

    static boolean ready() {
        return local != null && local.contains("strength");
    }

    static int getInt(String str, int i) {
        return has(str) ? remote.getInt(str, i) : Hook.prefs.getInt(str, i);
    }

    static boolean getBoolean(String str, boolean z) {
        return has(str) ? remote.getBoolean(str, z) : Hook.prefs.getBoolean(str, z);
    }

    static String getString(String str, String str2) {
        return has(str) ? remote.getString(str, str2) : Hook.prefs.getString(str, str2);
    }
}
