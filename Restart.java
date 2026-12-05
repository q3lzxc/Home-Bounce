package com.wobble.homebounce;

import android.app.Activity;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;

final class Restart extends Thread {
    private final Activity activity;

    private Restart(Activity activity) {
        this.activity = activity;
    }

    static void start(Activity activity) {
        new Restart(activity).start();
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        String[] strArr = {"su", "/system/bin/su", "/system_ext/bin/su", "/product/bin/su", "/sbin/su", "/debug_ramdisk/su", "/data/adb/ksu/bin/su", "/data/adb/ap/bin/su"};
        String str = "/system/bin/am force-stop com.sec.android.app.launcher || /system/bin/killall com.sec.android.app.launcher\nexit $?\n";
        String str2 = null;
        String str3 = "su not found";
        boolean z = false;
        for (int i = 0; i < strArr.length && !z; i++) {
            try {
                Process start = new ProcessBuilder(strArr[i]).redirectErrorStream(true).start();
                String str4 = "";
                try {
                    OutputStream outputStream = start.getOutputStream();
                    outputStream.write(str.getBytes("UTF-8"));
                    outputStream.close();
                } catch (Exception e) {
                }
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(start.getInputStream()));
                while (true) {
                    String readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        break;
                    } else {
                        str4 = readLine;
                    }
                }
                int waitFor = start.waitFor();
                z = waitFor == 0;
                if (!z && str2 == null) {
                    str2 = "exit " + waitFor + " " + str4;
                }
            } catch (Exception e2) {
                str3 = String.valueOf(e2.getMessage());
            }
        }
        Activity activity = this.activity;
        Activity activity2 = this.activity;
        if (str2 == null) {
            str2 = str3;
        }
        activity.runOnUiThread(new Show(activity2, z, str2));
    }

    static final class Show implements Runnable {
        private final Activity activity;
        private final String detail;
        private final boolean ok;

        Show(Activity activity, boolean z, String str) {
            this.activity = activity;
            this.ok = z;
            this.detail = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            String str;
            try {
                Field declaredField = this.activity.getClass().getDeclaredField("s");
                declaredField.setAccessible(true);
                String[] strArr = (String[]) declaredField.get(this.activity);
                str = this.ok ? strArr[48] : strArr[49] + "\n" + this.detail;
            } catch (Exception e) {
                str = this.ok ? "OK" : this.detail;
            }
            Toast.makeText(this.activity, str, 1).show();
        }
    }
}
