package com.wobble.homebounce;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.wobble.homebounce.Fx;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;

public class SettingsActivity extends Activity {
    static final int ABOUT = 28;
    static final int ACCENT = 22;
    static final int ADVANCED = 23;
    static final int ANIM = 11;
    static final int AUTHOR = 36;
    static final int BOUNCE = 14;
    static final int BOUNCE_H = 15;
    static final int DARK = 21;
    static final int DEMO = 47;
    static final int DONE = 48;
    static final int EFFECT = 3;
    static final int EFFECTS = 30;
    static final int EFFECT_D = 4;
    static final int FADE = 33;
    static final int FAILED = 49;
    static final int FLIP = 42;
    static final int HOWTO = 26;
    static final int HOWTO_B = 27;
    static final int LANGUAGE = 17;
    static final int NORMAL = 9;
    static final int PRESETS = 7;
    static final int PREVIEW = 5;
    static final int PREVIEW_H = 6;
    static final int PROFILE_LOAD = 45;
    static final int PROFILE_SAVE = 44;
    static final int RANGE = 43;
    static final int RESET = 25;
    static final int RESTART = 46;
    static final int REVERSE = 34;
    static final int ROTATE = 31;
    static final int SETTINGS = 16;
    static final int SHAPE = 37;
    static final int SHRINK = 32;
    static final int SOFT = 8;
    static final int SPEED = 13;
    static final int STAIR = 38;
    static final int STRONG = 10;
    static final int SUB = 2;
    static final int SYSTEM = 19;
    static final int TARGET = 24;
    static final int THEME = 18;
    static final int TILT = 12;
    static final int VERSION = 29;
    static final int WIDGETS = 35;
    private int accent;
    private int bg;
    private int card;
    private boolean dark;
    private int fg;
    private boolean grad;
    private int muted;
    private LinearLayout root;
    private String[] s;
    private boolean settingsPage;
    private SharedPreferences sp;
    private SharedPreferences ui;
    static final String[] KEYS = {"strength", "stiffness", "bounce", "rotate", "shrink", "fade", "reverse", "widgets", "flip", "range", "shape", "blur", "blurstep"};
    static final int LIGHT = 20;
    static final int[] DEFAULTS = {50, 40, LIGHT, 0, 0, 0, 0, 1, 0, 70, 0, 0, 1};
    static final int[] ACCENTS = {-11581723, -16087809, -16734076, -1550068, -1685120, -6539595};
    static final int[] GRAD2 = {-5745161, -16718416, -7610290, -15821, -30116, -41800};
    private final ArrayList<String[]> langs = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable sendTask = new Runnable() {
        @Override // java.lang.Runnable
        public void run() {
            SettingsActivity.this.send();
        }
    };
    private final SharedPreferences.OnSharedPreferenceChangeListener sender = new SharedPreferences.OnSharedPreferenceChangeListener() {
        @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
            SettingsActivity.this.handler.removeCallbacks(SettingsActivity.this.sendTask);
            SettingsActivity.this.handler.postDelayed(SettingsActivity.this.sendTask, 150L);
        }
    };

    interface Pick {
        void pick(int i);
    }

    private void effectsCard() {
        Ui.fxCard(this, card(null), this.s, this.fg, this.muted, this.accent);
    }

    private static int endColor(int i) {
        int i2 = 0;
        while (true) {
            int[] iArr = ACCENTS;
            if (i2 >= iArr.length) {
                return i;
            }
            if (iArr[i2] == i) {
                return GRAD2[i2];
            }
            i2++;
        }
    }

    private static int mix(int i, int i2) {
        return (((i >>> SUB) & 4144959) + ((i2 >>> 1) & 8355711) + ((i2 >>> SUB) & 4144959)) | (-16777216);
    }

    private void motionBlur(LinearLayout linearLayout) {
        Ui.blurCard(this, linearLayout, this.sp, this.s, this.fg, this.muted, this.accent);
    }

    public void restartHome() {
        send();
        Restart.start(this);
    }

    public GradientDrawable shape(int i, float f) {
        int endColor;
        GradientDrawable gradientDrawable = new GradientDrawable();
        if (!this.grad || (endColor = endColor(i)) == i) {
            gradientDrawable.setColor(i);
            if (this.grad) {
                gradientDrawable.setStroke(dp(1.0f), (endColor(this.accent) & 16777215) | 1711276032);
            }
        } else {
            gradientDrawable.setColors(new int[]{i, endColor});
            gradientDrawable.setOrientation(GradientDrawable.Orientation.TL_BR);
        }
        gradientDrawable.setCornerRadius(dp(f));
        return gradientDrawable;
    }

    public void send() {
        Intent intent = new Intent("com.wobble.homebounce.SETTINGS").setPackage("com.sec.android.app.launcher");
        intent.putExtra("enabled", this.sp.getBoolean("enabled", true));
        intent.putExtra("target", this.sp.getString("target", ""));
        for (int i = 0; i < KEYS.length; i++) {
            intent.putExtra(KEYS[i], this.sp.getInt(KEYS[i], DEFAULTS[i]));
        }
        Extra.put(intent, this.sp);
        sendBroadcast(intent);
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.handler.removeCallbacks(this.sendTask);
        send();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        send();
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        try {
            this.sp = getSharedPreferences("settings", 1);
        } catch (Throwable th) {
            this.sp = getSharedPreferences("settings", 0);
        }
        this.ui = getSharedPreferences("ui", 0);
        this.sp.registerOnSharedPreferenceChangeListener(this.sender);
        this.settingsPage = bundle != null && bundle.getBoolean("page");
        loadLang();
        loadTheme();
        build();
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putBoolean("page", this.settingsPage);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (!this.settingsPage) {
            super.onBackPressed();
        } else {
            this.settingsPage = false;
            build();
        }
    }

    private void loadLang() {
        this.langs.clear();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(getAssets().open("lang.txt"), "UTF-8"));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    break;
                } else {
                    this.langs.add(readLine.replace("\\n", "\n").split("\\|"));
                }
            }
            bufferedReader.close();
            String string = this.ui.getString("lang", "");
            String deviceCode = string.isEmpty() ? deviceCode() : string;
            this.s = this.langs.get(0);
            Iterator<String[]> it = this.langs.iterator();
            while (it.hasNext()) {
                String[] next = it.next();
                if (next[0].equals(deviceCode)) {
                    this.s = next;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String deviceCode() {
        Locale locale = Locale.getDefault();
        String language = locale.getLanguage();
        if (language.equals("id")) {
            return "in";
        }
        if (language.equals("zh")) {
            return "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry()) || "HK".equals(locale.getCountry()) ? "zh-TW" : "zh-CN";
        }
        return language;
    }

    private void loadTheme() {
        int i;
        int i2;
        boolean z = true;
        int i3 = this.ui.getInt("theme", 0);
        boolean z2 = (getResources().getConfiguration().uiMode & DONE) == SHRINK;
        if (i3 < SUB && (i3 != 0 || !z2)) {
            z = false;
        }
        this.dark = z;
        this.accent = ACCENTS[this.ui.getInt("accent", 0)];
        if (i3 == EFFECT) {
            i = -16777216;
        } else {
            i = this.dark ? -15658732 : -855305;
        }
        this.bg = i;
        if (i3 == EFFECT) {
            i2 = -15592940;
        } else {
            i2 = this.dark ? -14803421 : -1;
        }
        this.card = i2;
        this.fg = this.dark ? -723723 : -15198181;
        this.muted = this.dark ? -6184534 : -9737357;
        boolean z3 = false;
        if (i3 == EFFECT_D) {
            z3 = true;
            this.bg = -16054240;
            this.card = mix(this.accent, -15068128);
        }
        this.grad = z3;
        setTheme(this.dark ? R.style.Theme.Material.NoActionBar : R.style.Theme.Material.Light.NoActionBar);
        getWindow().setStatusBarColor(this.bg);
        getWindow().setNavigationBarColor(this.bg);
        getWindow().getDecorView().setSystemUiVisibility(this.dark ? 0 : 8208);
    }

    private int dp(float f) {
        return (int) ((getResources().getDisplayMetrics().density * f) + 0.5f);
    }

    private TextView text(String str, float f, int i, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        textView.setTextAlignment(PREVIEW);
        if (z) {
            textView.setTypeface(Typeface.create("sans-serif-medium", 0));
        }
        return textView;
    }

    private LinearLayout card(String str) {
        if (str != null) {
            TextView text = text(str, 13.0f, this.accent, true);
            text.setPadding(dp(8.0f), dp(20.0f), dp(8.0f), dp(8.0f));
            this.root.addView(text);
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(shape(this.card, 22.0f));
        linearLayout.setPadding(dp(18.0f), dp(14.0f), dp(18.0f), dp(14.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        if (str == null) {
            layoutParams.topMargin = dp(14.0f);
        }
        this.root.addView(linearLayout, layoutParams);
        Ui.card(linearLayout, this.fg);
        return linearLayout;
    }

    private TextView button(String str, boolean z) {
        int i;
        TextView text = text(str, 14.0f, z ? -1 : this.fg, true);
        text.setGravity(LANGUAGE);
        text.setTextAlignment(EFFECT_D);
        text.setPadding(dp(10.0f), dp(11.0f), dp(10.0f), dp(11.0f));
        if (z) {
            i = this.accent;
        } else {
            i = this.dark ? -13882317 : -1315856;
        }
        text.setBackground(shape(i, 14.0f));
        return text;
    }

    public void build() {
        Keep.before(this);
        ScrollView scrollView = new ScrollView(this);
        int i = this.bg;
        scrollView.setBackgroundColor(i);
        if (this.grad) {
            int i2 = this.accent;
            scrollView.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{mix(i2, i), i, mix(endColor(i2), i)}));
        }
        scrollView.setFillViewport(true);
        this.root = new LinearLayout(this);
        this.root.setOrientation(1);
        this.root.setPadding(dp(16.0f), dp(16.0f), dp(16.0f), dp(32.0f));
        boolean z = this.s[0].equals("ar") || this.s[0].equals("ur");
        scrollView.setLayoutDirection(z ? 1 : 0);
        scrollView.addView(this.root);
        header(z);
        if (this.settingsPage) {
            settings();
        } else {
            home();
        }
        setContentView(scrollView);
        Ui.polish(this, scrollView, this.accent);
        Keep.after(this);
    }

    private void header(boolean z) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(SETTINGS);
        linearLayout.setPadding(dp(4.0f), dp(8.0f), 0, dp(14.0f));
        if (this.settingsPage) {
            TextView button = button(z ? "→" : "←", false);
            button.setContentDescription("Back");
            button.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.onBackPressed();
                }
            });
            linearLayout.addView(button, dp(46.0f), dp(46.0f));
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(this.settingsPage ? 14.0f : 0.0f), 0, dp(this.settingsPage ? 14.0f : 0.0f), 0);
        linearLayout2.addView(text(this.settingsPage ? this.s[SETTINGS] : "Home Bounce", 28.0f, this.fg, true));
        if (!this.settingsPage) {
            linearLayout2.addView(text(this.s[SUB], 14.0f, this.muted, false));
        }
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (!this.settingsPage) {
            TextView button2 = button("⚙", false);
            button2.setTextSize(20.0f);
            button2.setPadding(0, 0, 0, 0);
            button2.setContentDescription(this.s[SETTINGS]);
            button2.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.settingsPage = true;
                    SettingsActivity.this.build();
                }
            });
            linearLayout.addView(button2, dp(46.0f), dp(46.0f));
        }
        this.root.addView(linearLayout);
    }

    private void home() {
        LinearLayout card = card(null);
        Switch r1 = new Switch(this);
        r1.setText(this.s[EFFECT]);
        r1.setTextSize(18.0f);
        r1.setTextColor(this.fg);
        r1.setChecked(this.sp.getBoolean("enabled", true));
        tint(r1);
        r1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SettingsActivity.this.sp.edit().putBoolean("enabled", z).apply();
            }
        });
        card.addView(r1, new LinearLayout.LayoutParams(-1, -2));
        card.addView(text(this.s[EFFECT_D], 13.0f, this.muted, false));
        LinearLayout card2 = card(this.s[PREVIEW]);
        card2.addView(new Preview(this, this), new LinearLayout.LayoutParams(-1, dp(250.0f)));
        TextView text = text(this.s[PREVIEW_H], 12.0f, this.muted, false);
        text.setTextAlignment(EFFECT_D);
        card2.addView(text, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout card3 = card(this.s[PRESETS]);
        LinearLayout linearLayout = new LinearLayout(this);
        int[][] iArr = {new int[]{EFFECTS, EFFECTS, 0}, new int[]{50, 40, LIGHT}, new int[]{80, WIDGETS, 70}};
        for (int i = 0; i < EFFECT; i++) {
            final int[] iArr2 = iArr[i];
            TextView button = button(this.s[i + SOFT], this.sp.getInt("strength", 50) == iArr2[0] && this.sp.getInt("stiffness", 40) == iArr2[1] && this.sp.getInt("bounce", LIGHT) == iArr2[SUB]);
            button.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.save(iArr2[0], iArr2[1], iArr2[SettingsActivity.SUB]);
                    SettingsActivity.this.build();
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(dp(4.0f), 0, dp(4.0f), 0);
            linearLayout.addView(button, layoutParams);
        }
        card3.addView(linearLayout);
        LinearLayout card4 = card(this.s[ANIM]);
        seek(card4, this.s[TILT], "strength", 50);
        seek(card4, this.s[SPEED], "stiffness", 40);
        seek(card4, this.s[BOUNCE], "bounce", LIGHT);
        card4.addView(text(this.s[BOUNCE_H], 12.0f, this.muted, false));
        seek(card4, this.s[RANGE], "range", 70);
        String[] strArr = {this.s[STAIR], this.s[39], this.s[40], this.s[41]};
        int i2 = this.sp.getInt("shape", 0);
        picker((View) item(card4, this.s[SHAPE], strArr[i2]).getParent(), this.s[SHAPE], strArr, i2, new Pick() {
            @Override // com.wobble.homebounce.SettingsActivity.Pick
            public void pick(int i3) {
                SettingsActivity.this.sp.edit().putInt("shape", i3).apply();
            }
        });
        TextView button2 = button(this.s[RESET], false);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Extra.reset(SettingsActivity.this.sp.edit().remove("rotate").remove("shrink").remove("fade").remove("reverse").remove("widgets").remove("flip").remove("range").remove("shape").remove("blur").remove("blurstep")).apply();
                SettingsActivity.this.save(50, 40, SettingsActivity.LIGHT);
                SettingsActivity.this.build();
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = dp(14.0f);
        card4.addView(button2, layoutParams2);
        LinearLayout card5 = card(this.s[EFFECTS]);
        seek(card5, this.s[ROTATE], "rotate", 0);
        seek(card5, this.s[SHRINK], "shrink", 0);
        seek(card5, this.s[FADE], "fade", 0);
        seek(card5, this.s[FLIP], "flip", 0);
        Extra.rows(this, card5);
        flag(card5, this.s[REVERSE], "reverse", 0);
        flag(card5, this.s[WIDGETS], "widgets", 1);
        motionBlur(card(this.s[50]));
        action(card(null), this.s[RESTART], new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                SettingsActivity.this.restartHome();
            }
        });
        card(this.s[HOWTO]).addView(text(this.s[HOWTO_B], 14.0f, this.fg, false));
    }

    private void flag(LinearLayout linearLayout, String str, final String str2, int i) {
        Switch r2 = new Switch(this);
        r2.setText(str);
        r2.setTextSize(15.0f);
        r2.setTextColor(this.fg);
        r2.setPadding(0, dp(12.0f), 0, 0);
        r2.setChecked(this.sp.getInt(str2, i) == 1);
        tint(r2);
        r2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SettingsActivity.this.sp.edit().putInt(str2, z ? 1 : 0).apply();
            }
        });
        linearLayout.addView(r2, new LinearLayout.LayoutParams(-1, -2));
    }

    private void action(LinearLayout linearLayout, String str, final Runnable runnable) {
        TextView button = button(str, false);
        button.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, dp(5.0f), 0, dp(5.0f));
        linearLayout.addView(button, layoutParams);
    }

    public void toast(String str) {
        Toast.makeText(this, str, 0).show();
    }

    class AnonymousClass12 extends Thread {
        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            int waitFor;
            boolean z = false;
            String str = "";
            int i = 0;
            String[] strArr = {"su", "/system/bin/su", "/system/xbin/su", "/sbin/su", "/data/adb/ksu/bin/su", "/data/adb/ap/bin/su", "/debug_ramdisk/su"};
            while (true) {
                if (i >= strArr.length) {
                    break;
                }
                try {
                    waitFor = Runtime.getRuntime().exec(new String[]{strArr[i], "-c", "am force-stop com.sec.android.app.launcher || pkill -9 -f com.sec.android.app.launcher || killall com.sec.android.app.launcher"}).waitFor();
                } catch (Exception e) {
                    str = e.getClass().getSimpleName();
                }
                if (waitFor == 0) {
                    z = true;
                    break;
                } else {
                    str = "exit ".concat(String.valueOf(waitFor));
                    i++;
                }
            }
            SettingsActivity settingsActivity = SettingsActivity.this;
            String[] strArr2 = settingsActivity.s;
            final String concat = z ? strArr2[SettingsActivity.DONE] : strArr2[SettingsActivity.FAILED].concat(" (").concat(str).concat(")");
            settingsActivity.runOnUiThread(new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    SettingsActivity.this.toast(concat);
                }
            });
        }

        AnonymousClass12() {
        }
    }

    public void save(int i, int i2, int i3) {
        this.sp.edit().putInt("strength", i).putInt("stiffness", i2).putInt("bounce", i3).apply();
    }

    private void tint(Switch r8) {
        int[][] iArr = {new int[]{R.attr.state_checked}, new int[0]};
        r8.setThumbTintList(new ColorStateList(iArr, new int[]{this.accent, -4342339}));
        r8.setTrackTintList(new ColorStateList(iArr, new int[]{this.accent, -7697782}));
    }

    private void seek(LinearLayout linearLayout, String str, final String str2, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setPadding(0, dp(8.0f), 0, 0);
        linearLayout2.addView(text(str, 15.0f, this.fg, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView text = text(String.valueOf(this.sp.getInt(str2, i)), 15.0f, this.accent, true);
        linearLayout2.addView(text);
        linearLayout.addView(linearLayout2);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(this.sp.getInt(str2, i));
        seekBar.setProgressTintList(ColorStateList.valueOf(this.accent));
        seekBar.setThumbTintList(ColorStateList.valueOf(this.accent));
        seekBar.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i2, boolean z) {
                text.setText(String.valueOf(i2));
                SettingsActivity.this.sp.edit().putInt(str2, i2).apply();
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }
        });
        linearLayout.addView(seekBar, new LinearLayout.LayoutParams(-1, -2));
    }

    private TextView item(LinearLayout linearLayout, String str, String str2) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(SETTINGS);
        linearLayout2.setPadding(0, dp(10.0f), 0, dp(10.0f));
        linearLayout2.addView(text(str, 16.0f, this.fg, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView text = text(str2, 14.0f, this.accent, true);
        linearLayout2.addView(text);
        linearLayout.addView(linearLayout2);
        return text;
    }

    private void settings() {
        LinearLayout card = card(null);
        String string = this.ui.getString("lang", "");
        String[] strArr = new String[this.langs.size() + 1];
        strArr[0] = this.s[SYSTEM];
        int i = 0;
        for (int i2 = 0; i2 < this.langs.size(); i2++) {
            strArr[i2 + 1] = this.langs.get(i2)[1];
            if (this.langs.get(i2)[0].equals(string)) {
                i = i2 + 1;
            }
        }
        picker((View) item(card, this.s[LANGUAGE], strArr[i]).getParent(), this.s[LANGUAGE], strArr, i, new Pick() {
            @Override // com.wobble.homebounce.SettingsActivity.Pick
            public void pick(int i3) {
                SettingsActivity.this.ui.edit().putString("lang", i3 == 0 ? "" : ((String[]) SettingsActivity.this.langs.get(i3 - 1))[0]).apply();
            }
        });
        String[] strArr2 = {this.s[SYSTEM], this.s[LIGHT], this.s[DARK], "AMOLED", "Gradient mode"};
        int i3 = this.ui.getInt("theme", 0);
        picker((View) item(card, this.s[THEME], strArr2[i3]).getParent(), this.s[THEME], strArr2, i3, new Pick() {
            @Override // com.wobble.homebounce.SettingsActivity.Pick
            public void pick(int i4) {
                SettingsActivity.this.ui.edit().putInt("theme", i4).apply();
            }
        });
        LinearLayout card2 = card(this.s[ACCENT]);
        LinearLayout linearLayout = new LinearLayout(this);
        final int i4 = 0;
        while (i4 < ACCENTS.length) {
            TextView text = text(i4 == this.ui.getInt("accent", 0) ? "✓" : "", 18.0f, -1, true);
            text.setGravity(LANGUAGE);
            text.setTextAlignment(EFFECT_D);
            text.setBackground(shape(ACCENTS[i4], 100.0f));
            text.setContentDescription(this.s[ACCENT] + " " + (i4 + 1));
            text.setOnClickListener(new View.OnClickListener() {
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.ui.edit().putInt("accent", i4).apply();
                    SettingsActivity.this.recreate();
                }
            });
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setGravity(LANGUAGE);
            linearLayout2.addView(text, dp(40.0f), dp(40.0f));
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            i4++;
        }
        card2.addView(linearLayout);
        effectsCard();
        LinearLayout card3 = card(this.s[ADVANCED]);
        card3.addView(text(this.s[TARGET], 13.0f, this.muted, false));
        EditText editText = new EditText(this);
        editText.setSingleLine(true);
        editText.setTextColor(this.fg);
        editText.setText(this.sp.getString("target", ""));
        editText.addTextChangedListener(new TextWatcher() {
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i5, int i6, int i7) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i5, int i6, int i7) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                SettingsActivity.this.sp.edit().putString("target", editable.toString()).apply();
            }
        });
        card3.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout card4 = card(this.s[ABOUT]);
        item(card4, this.s[AUTHOR], "@q3lzxc");
        item(card4, this.s[VERSION], "v1");
    }

    private void picker(View view, final String str, final String[] strArr, final int i, final Pick pick) {
        view.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                new AlertDialog.Builder(SettingsActivity.this, SettingsActivity.this.dark ? R.style.Theme.Material.Dialog.Alert : R.style.Theme.Material.Light.Dialog.Alert).setTitle(str).setSingleChoiceItems(strArr, i, new DialogInterface.OnClickListener() {
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i2) {
                        pick.pick(i2);
                        dialogInterface.dismiss();
                        SettingsActivity.this.recreate();
                    }
                }).show();
            }
        });
    }

    class Preview extends ViewGroup {
        private final Runnable frame;
        private final Fx fx;
        private float lastX;
        private boolean running;
        final SettingsActivity this$0;

        Preview(SettingsActivity settingsActivity, Context context) {
            super(context);
            this.this$0 = settingsActivity;
            this.fx = new Fx();
            this.frame = new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    boolean step = Preview.this.fx.step();
                    int i2 = 0;
                    while (i2 < Preview.this.getChildCount()) {
                        View childAt = Preview.this.getChildAt(i2);
                        if (i2 != 0 || Preview.this.fx.widgets) {
                            Preview.this.fx.transform(childAt, i2 == 0 ? 0 : ((i2 - 1) / SettingsActivity.EFFECT_D) + 1, SettingsActivity.EFFECT_D, Preview.this.getWidth());
                        } else {
                            childAt.setRotation(0.0f);
                            childAt.setRotationY(0.0f);
                            childAt.setTranslationX(0.0f);
                        }
                        i2++;
                    }
                    if (step) {
                        Preview.this.running = false;
                    } else {
                        Preview.this.postOnAnimation(this);
                    }
                }
            };
            setClipChildren(false);
            for (int i = 0; i < SettingsActivity.SPEED; i++) {
                View view = new View(context);
                view.setBackground(settingsActivity.shape(settingsActivity.accent, i == 0 ? 16.0f : 13.0f));
                addView(view);
            }
        }

        @Override // android.view.ViewGroup, android.view.View
        protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
            int i5 = (i3 - i) / SettingsActivity.PREVIEW;
            int i6 = (i4 - i2) / SettingsActivity.EFFECT_D;
            int min = (int) (Math.min(i5, i6) * 0.62f);
            getChildAt(0).layout((int) (i5 * 0.6f), (i6 / SettingsActivity.SUB) - (min / SettingsActivity.SUB), (int) (i5 * 4.4f), (i6 / SettingsActivity.SUB) + (min / SettingsActivity.SUB));
            for (int i7 = 1; i7 < getChildCount(); i7++) {
                int i8 = (((i7 - 1) % SettingsActivity.EFFECT_D) + 1) * i5;
                int i9 = ((((i7 - 1) / SettingsActivity.EFFECT_D) + 1) * i6) + (i6 / SettingsActivity.SUB);
                getChildAt(i7).layout(i8 - (min / SettingsActivity.SUB), i9 - (min / SettingsActivity.SUB), i8 + (min / SettingsActivity.SUB), i9 + (min / SettingsActivity.SUB));
            }
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (motionEvent.getAction() == 0) {
                getParent().requestDisallowInterceptTouchEvent(true);
            } else if (motionEvent.getAction() == SettingsActivity.SUB && this.this$0.sp.getBoolean("enabled", true)) {
                load();
                kick(this.lastX - motionEvent.getX());
            }
            this.lastX = motionEvent.getX();
            return true;
        }

        private void kick(float f) {
            this.fx.noteScroll((int) f);
            this.fx.push(f, getWidth() * this.fx.range * 0.67f);
            if (!this.running) {
                this.running = true;
                this.fx.last = System.nanoTime();
                postOnAnimation(this.frame);
            }
        }

        private void load() {
            this.fx.load(new Fx.Prefs() {
                @Override // com.wobble.homebounce.Fx.Prefs
                public int get(String str, int i) {
                    return Preview.this.this$0.sp.getInt(str, i);
                }
            });
        }
    }
}
