package com.wobble.homebounce;

import android.R;
import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

final class Keep implements View.OnLayoutChangeListener {
    private static boolean builtSettings;
    private static int y;
    private final int target;

    private Keep(int i) {
        this.target = i;
    }

    static void before(Activity activity) {
        View current = current(activity);
        y = current == null ? 0 : current.getScrollY();
    }

    static void after(Activity activity) {
        boolean booleanValue = ((Boolean) Extra.field(activity, "settingsPage")).booleanValue();
        View current = current(activity);
        if (current != null && y > 0 && booleanValue == builtSettings) {
            current.addOnLayoutChangeListener(new Keep(y));
        }
        builtSettings = booleanValue;
    }

    private static View current(Activity activity) {
        View findViewById = activity.findViewById(R.id.content);
        if (!(findViewById instanceof ViewGroup) || ((ViewGroup) findViewById).getChildCount() == 0) {
            return null;
        }
        return ((ViewGroup) findViewById).getChildAt(0);
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        view.removeOnLayoutChangeListener(this);
        view.scrollTo(0, this.target);
    }
}
