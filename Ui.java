package com.wobble.homebounce;

import android.R;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

final class Ui {
    Ui() {
    }

    static boolean fx(Activity activity) {
        return activity.getSharedPreferences("ui", 0).getBoolean("fx", true);
    }

    static int dp(View view, float f) {
        return (int) ((view.getResources().getDisplayMetrics().density * f) + 0.5f);
    }

    static int alpha(int i, int i2) {
        return (16777215 & i) | (i2 << 24);
    }

    static GradientDrawable round(int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(f);
        return gradientDrawable;
    }

    static TextView label(Activity activity, String str, float f, int i, boolean z) {
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        textView.setTextAlignment(5);
        if (z) {
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        }
        return textView;
    }

    static void press(View view, int i, float f) {
        view.setForeground(new RippleDrawable(ColorStateList.valueOf(alpha(i, 85)), null, round(-1, dp(view, f))));
        view.setOnTouchListener(new Press(i));
    }

    static final class Press implements View.OnTouchListener {
        private final int accent;

        Press(int i) {
            this.accent = i;
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            Burst.touch(view, motionEvent);
            if (view.isEnabled()) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90L).setInterpolator(new DecelerateInterpolator()).start();
                    Ui.glow(view, motionEvent.getX(), motionEvent.getY(), this.accent);
                } else if (actionMasked == 1 || actionMasked == 3) {
                    view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(320L).setInterpolator(new OvershootInterpolator(1.0f)).start();
                    if (actionMasked == 1) {
                        view.performHapticFeedback(3);
                    }
                }
            }
            return false;
        }
    }

    static void glow(View view, float f, float f2, int i) {
    }

    static void polish(Activity activity, View view, int i) {
        Burst.attach(activity, view);
        boolean fx = fx(activity);
        if (view instanceof Switch) {
            if (fx) {
                view.setOnTouchListener(new Tick());
                return;
            }
            return;
        }
        if (!(view instanceof SeekBar) && !(view instanceof Segments)) {
            if (view instanceof TextView) {
                if (fx && view.hasOnClickListeners()) {
                    press(view, i, 14.0f);
                    return;
                }
                return;
            }
            if (view instanceof ViewGroup) {
                if (fx && view.hasOnClickListeners()) {
                    press(view, i, 12.0f);
                }
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i2 = 0; i2 < viewGroup.getChildCount(); i2++) {
                    polish(activity, viewGroup.getChildAt(i2), i);
                }
            }
        }
    }

    static final class Tick implements View.OnTouchListener {
        Tick() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            Burst.touch(view, motionEvent);
            if (motionEvent.getActionMasked() == 1) {
                view.performHapticFeedback(3);
                return false;
            }
            return false;
        }
    }

    static void card(LinearLayout linearLayout, int i) {
        if (linearLayout.getBackground() instanceof GradientDrawable) {
            GradientDrawable gradientDrawable = (GradientDrawable) linearLayout.getBackground();
            if (((Activity) linearLayout.getContext()).getSharedPreferences("ui", 0).getInt("theme", 0) != 4) {
                gradientDrawable.setStroke(dp(linearLayout, 1.0f), alpha(i, 22));
            }
        }
        linearLayout.setElevation(dp(linearLayout, 2.0f));
    }

    static void tint(Switch r7, int i) {
        int[][] iArr = {new int[]{R.attr.state_checked}, new int[0]};
        r7.setThumbTintList(new ColorStateList(iArr, new int[]{i, -4342339}));
        r7.setTrackTintList(new ColorStateList(iArr, new int[]{i, -7697782}));
    }

    static Switch toggle(Activity activity, String str, boolean z, int i, int i2) {
        Switch r0 = new Switch(activity);
        r0.setText(str);
        r0.setTextSize(16.0f);
        r0.setTextColor(i);
        r0.setChecked(z);
        r0.setPadding(0, dp(r0, 6.0f), 0, dp(r0, 6.0f));
        tint(r0, i2);
        return r0;
    }

    static void blurCard(Activity activity, LinearLayout linearLayout, final SharedPreferences sharedPreferences, String[] strArr, int i, int i2, int i3) {
        boolean z = sharedPreferences.getInt("blur", 0) == 1;
        Switch r9 = toggle(activity, strArr[51], z, i, i3);
        linearLayout.addView(r9, new LinearLayout.LayoutParams(-1, -2));
        final LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        TextView label = label(activity, strArr[55], 13.0f, i2, false);
        label.setPadding(0, dp(linearLayout2, 8.0f), 0, dp(linearLayout2, 8.0f));
        linearLayout2.addView(label);
        final Segments segments = new Segments(activity, new String[]{strArr[52], strArr[53], strArr[54]}, Math.max(0, Math.min(2, sharedPreferences.getInt("blurstep", 1))), sharedPreferences, i, i3);
        linearLayout2.addView(segments, new LinearLayout.LayoutParams(-1, dp(linearLayout2, 48.0f)));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        segments.enable(z);
        linearLayout2.setAlpha(z ? 1.0f : 0.38f);
        r9.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                sharedPreferences.edit().putInt("blur", z2 ? 1 : 0).apply();
                segments.enable(z2);
                float f = z2 ? 1.0f : 0.38f;
                if (!Ui.fx((Activity) compoundButton.getContext())) {
                    linearLayout2.setAlpha(f);
                } else {
                    linearLayout2.animate().alpha(f).setDuration(220L).start();
                }
            }
        });
    }

    static final class Segments extends FrameLayout {
        private final int fg;
        private final TextView[] items;
        private final View pill;
        private int sel;
        private final SharedPreferences sp;

        Segments(Activity activity, String[] strArr, int i, SharedPreferences sharedPreferences, int i2, int i3) {
            super(activity);
            this.items = new TextView[3];
            this.sp = sharedPreferences;
            this.fg = i2;
            this.sel = i;
            int dp = Ui.dp(this, 4.0f);
            setBackground(Ui.round(Ui.alpha(i2, 20), Ui.dp(this, 16.0f)));
            setPadding(dp, dp, dp, dp);
            this.pill = new View(activity);
            this.pill.setBackground(Ui.round(i3, Ui.dp(this, 13.0f)));
            this.pill.setElevation(Ui.dp(this, 2.0f));
            addView(this.pill, new FrameLayout.LayoutParams(0, -1, 3));
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setElevation(Ui.dp(this, 3.0f));
            linearLayout.setLayoutDirection(0);
            setLayoutDirection(0);
            for (int i4 = 0; i4 < 3; i4++) {
                TextView label = Ui.label(activity, strArr[i4], 14.0f, i2, true);
                label.setGravity(17);
                label.setTextAlignment(1);
                label.setMaxLines(2);
                label.setOnClickListener(new Choose(this, i4));
                if (Ui.fx(activity)) {
                    Ui.press(label, i3, 13.0f);
                }
                this.items[i4] = label;
                linearLayout.addView(label, new LinearLayout.LayoutParams(0, -1, 1.0f));
            }
            addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
            colors();
        }

        private void colors() {
            int i = 0;
            while (i < 3) {
                this.items[i].setTextColor(i == this.sel ? -1 : this.fg);
                this.items[i].setSelected(i == this.sel);
                i++;
            }
        }

        void enable(boolean z) {
            for (TextView textView : this.items) {
                textView.setEnabled(z);
            }
        }

        void choose(int i) {
            if (i != this.sel) {
                this.sel = i;
                this.sp.edit().putInt("blurstep", i).apply();
                colors();
                float width = this.pill.getWidth() * i;
                if (Ui.fx((Activity) getContext())) {
                    this.pill.animate().translationX(width).setDuration(300L).setInterpolator(new OvershootInterpolator(1.2f)).start();
                } else {
                    this.pill.setTranslationX(width);
                }
            }
        }

        @Override // android.widget.FrameLayout, android.view.View
        protected void onMeasure(int i, int i2) {
            this.pill.getLayoutParams().width = ((View.MeasureSpec.getSize(i) - getPaddingLeft()) - getPaddingRight()) / 3;
            super.onMeasure(i, i2);
        }

        @Override // android.widget.FrameLayout, android.view.ViewGroup, android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            super.onLayout(z, i, i2, i3, i4);
            if (z) {
                this.pill.setTranslationX(this.sel * this.pill.getLayoutParams().width);
            }
        }
    }

    static final class Choose implements View.OnClickListener {
        private final int i;
        private final Segments s;

        Choose(Segments segments, int i) {
            this.s = segments;
            this.i = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.s.choose(this.i);
        }
    }

    static void fxCard(final Activity activity, LinearLayout linearLayout, String[] strArr, int i, int i2, final int i3) {
        Switch r0 = toggle(activity, strArr[56], fx(activity), i, i3);
        linearLayout.addView(r0, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(label(activity, strArr[57], 13.0f, i2, false));
        r0.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                activity.getSharedPreferences("ui", 0).edit().putBoolean("fx", z).apply();
                View findViewById = activity.findViewById(R.id.content);
                if (!z) {
                    Ui.clear(findViewById);
                } else {
                    Ui.polish(activity, findViewById, i3);
                }
            }
        });
    }

    static void clear(View view) {
        view.setOnTouchListener(null);
        view.setForeground(null);
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                clear(viewGroup.getChildAt(i));
            }
        }
    }
}
