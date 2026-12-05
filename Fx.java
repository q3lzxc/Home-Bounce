package com.wobble.homebounce;

import android.view.View;
import java.util.WeakHashMap;

final class Fx {
    static final WeakHashMap EASE = new WeakHashMap();
    float damp;
    float dir;
    float fade;
    float flip;
    float lag;
    long last;
    float latch;
    long latchT;
    boolean reverse;
    float rotate;
    int shape;
    float shrink;
    float sp;
    long spT;
    float stiff;
    float strength;
    float vel;
    boolean enabled = true;
    boolean widgets = true;
    boolean blurOn = true;
    float blurMul = 1.0f;
    float tmul = 1.0f;
    float range = 0.45f;

    interface Prefs {
        int get(String str, int i);
    }

    static float ease(View view, float f) {
        float f2;
        WeakHashMap weakHashMap = EASE;
        Float f3 = (Float) weakHashMap.get(view);
        if (f3 == null) {
            f2 = f;
        } else {
            float floatValue = f3.floatValue();
            f2 = floatValue + ((f - floatValue) * 0.2f);
        }
        weakHashMap.put(view, Float.valueOf(f2));
        return f2;
    }

    void noteScroll(int i) {
        long nanoTime = System.nanoTime();
        long j = this.spT;
        this.spT = nanoTime;
        float max = Math.max(0.004f, (nanoTime - j) / 1.0E9f);
        float abs = Math.abs(i) / max;
        if (0.15f < max) {
            this.sp = abs * 0.5f;
        } else {
            this.sp = (this.sp * 0.6f) + (abs * 0.4f);
        }
    }

    void push(float f, float f2) {
        long nanoTime = System.nanoTime();
        long j = this.latchT;
        this.latchT = nanoTime;
        if (nanoTime - j > 100000000) {
            this.latch = 0.0f;
        }
        float f3 = this.latch;
        if (f3 == 0.0f) {
            if (Math.abs(f) < 2.0f) {
                return;
            } else {
                this.latch = Math.signum(f);
            }
        } else if (f3 * f < 0.0f) {
            return;
        }
        this.lag = Math.max(-f2, Math.min(f2, this.lag + (this.strength * f)));
    }

    Fx() {
    }

    void load(Prefs prefs) {
        Extra.load(prefs);
        this.strength = prefs.get("strength", 50) / 100.0f;
        float f = prefs.get("stiffness", 40);
        this.stiff = (f * f * 0.0381f) + 20.0f;
        this.damp = (1.1f - ((prefs.get("bounce", 20) / 100.0f) * 0.98f)) * 2.0f * ((float) Math.sqrt(this.stiff));
        this.rotate = prefs.get("rotate", 0) / 100.0f;
        this.shrink = prefs.get("shrink", 0) / 100.0f;
        this.fade = prefs.get("fade", 0) / 100.0f;
        this.flip = prefs.get("flip", 0) / 100.0f;
        this.range = 0.1f + (prefs.get("range", 70) * 0.005f);
        this.shape = prefs.get("shape", 0);
        this.reverse = prefs.get("reverse", 0) == 1;
        this.widgets = prefs.get("widgets", 1) == 1;
        if (prefs.get("blur", 0) == 1) {
            this.blurOn = true;
        } else {
            this.blurOn = false;
        }
        int i = prefs.get("blurstep", 1);
        float f2 = i == 0 ? 0.7f : 1.2f;
        if (i == 2) {
            f2 = 2.2f;
        }
        this.blurMul = f2;
    }

    boolean step() {
        long nanoTime = System.nanoTime();
        float max = Math.max(0.0f, Math.min((nanoTime - this.last) / 1.0E9f, 0.032f));
        this.last = nanoTime;
        this.sp *= Math.max(0.0f, 1.0f - (6.0f * max));
        for (int i = 0; i < 4; i++) {
            this.vel += ((((-this.stiff) * this.lag) - (this.damp * this.vel)) * max) / 4.0f;
            this.lag += (this.vel * max) / 4.0f;
        }
        if (Math.abs(this.lag) >= 0.5f || Math.abs(this.vel) >= 8.0f) {
            return false;
        }
        this.lag = 0.0f;
        this.latch = 0.0f;
        this.vel = 0.0f;
        this.sp = 0.0f;
        return true;
    }

    void transform(View view, int i, int i2, float f) {
        if (this.reverse) {
            i = (i2 - 1) - i;
        }
        float f2 = i2 > 1 ? i / (i2 - 1) : 0.0f;
        if (this.shape == 1) {
            f2 = i % 2 == 0 ? 0.6f : -0.6f;
        } else if (this.shape == 2) {
            f2 = Math.abs((f2 * 2.0f) - 1.0f);
        } else if (this.shape == 3) {
            f2 = 1.0f - Math.abs((f2 * 2.0f) - 1.0f);
        }
        view.setTranslationX(f2 * this.lag * this.tmul);
        Blur.set(view, !this.blurOn ? 0.0f : Math.min(4.0f, (Math.abs(this.vel * f2) + this.sp) * 0.00125f) * this.blurMul);
        float max = Math.max(-1.0f, Math.min(1.0f, this.lag / Math.max(1.0f, 0.12f * f)));
        float abs = Math.abs(max);
        float f3 = 0.0f;
        float f4 = this.rotate;
        if (f4 > 0.0f) {
            f3 = f4 * 25.0f * max;
        }
        view.setRotation(f3);
        float f5 = 1.0f;
        float f6 = this.shrink;
        if (f6 > 0.0f) {
            f5 = 1.0f - ((f6 * 0.35f) * abs);
        }
        if (f3 != 0.0f) {
            double radians = Math.toRadians(f3);
            f5 *= 1.0f / (((float) Math.abs(Math.cos(radians))) + ((float) Math.abs(Math.sin(radians))));
        }
        view.setScaleX(f5);
        view.setScaleY(f5);
        float f7 = 0.0f;
        float f8 = this.flip;
        if (f8 > 0.0f) {
            f7 = max * f8 * 55.0f;
            view.setCameraDistance(view.getResources().getDisplayMetrics().densityDpi * 30.0f);
        }
        view.setRotationY(f7);
        float f9 = 1.0f;
        float f10 = this.fade;
        if (f10 > 0.0f) {
            f9 = 1.0f - ((f10 * 0.7f) * abs);
        }
        view.setAlpha(f9);
        Extra.apply(view, max, i, i2);
    }
}
