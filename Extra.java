package com.wobble.homebounce;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import com.wobble.homebounce.Fx;
import java.lang.reflect.Field;

final class Extra {
    static float jelly;

    Extra() {
    }

    static void load(Fx.Prefs prefs) {
        jelly = prefs.get("jelly", 0) / 100.0f;
    }

    static void apply(View view, float f, int i, int i2) {
        float abs = jelly * 0.35f * Math.abs(f);
        view.setScaleX(view.getScaleX() * (1.0f + abs));
        view.setScaleY((1.0f - abs) * view.getScaleY());
    }

    static SharedPreferences.Editor reset(SharedPreferences.Editor editor) {
        return editor.remove("jelly");
    }

    static void put(Intent intent, SharedPreferences sharedPreferences) {
        intent.putExtra("jelly", sharedPreferences.getInt("jelly", 0));
    }

    static void rows(Context context, LinearLayout linearLayout) {
        SharedPreferences sharedPreferences = (SharedPreferences) field(context, "sp");
        String str = ((String[]) field(context, "s"))[58];
        int intValue = ((Integer) field(context, "fg")).intValue();
        int intValue2 = ((Integer) field(context, "accent")).intValue();
        float f = linearLayout.getResources().getDisplayMetrics().density;
        int i = sharedPreferences.getInt("jelly", 0);
        LinearLayout linearLayout2 = new LinearLayout(context);
        linearLayout2.setPadding(0, (int) ((8.0f * f) + 0.5f), 0, 0);
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(15.0f);
        textView.setTextColor(intValue);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView2 = new TextView(context);
        textView2.setText(String.valueOf(i));
        textView2.setTextSize(15.0f);
        textView2.setTextColor(intValue2);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        linearLayout2.addView(textView2);
        linearLayout.addView(linearLayout2);
        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(100);
        seekBar.setProgress(i);
        seekBar.setProgressTintList(ColorStateList.valueOf(intValue2));
        seekBar.setThumbTintList(ColorStateList.valueOf(intValue2));
        int i2 = (int) ((12.0f * f) + 0.5f);
        int i3 = (int) ((f * 10.0f) + 0.5f);
        seekBar.setPadding(i2, i3, i2, i3);
        seekBar.setOnSeekBarChangeListener(new Slide(sharedPreferences, textView2));
        linearLayout.addView(seekBar, new LinearLayout.LayoutParams(-1, -2));
    }

    static Object field(Object obj, String str) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.get(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static final class Slide implements SeekBar.OnSeekBarChangeListener {
        final TextView number;
        final SharedPreferences sp;

        Slide(SharedPreferences sharedPreferences, TextView textView) {
            this.sp = sharedPreferences;
            this.number = textView;
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
            this.number.setText(String.valueOf(i));
            this.sp.edit().putInt("jelly", i).apply();
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }
}
