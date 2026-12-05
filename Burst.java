package com.wobble.homebounce;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import java.lang.reflect.Field;

final class Burst extends Drawable implements ValueAnimator.AnimatorUpdateListener {
    private static final int BUTTON = 0;
    private static final int EMPTY = 3;
    private static final int SLIDE = 1;
    private static final int TRAIL = 2;
    private int count;
    private float d;
    private int kind;
    private View root;
    private float size;
    private float t;
    private float x;
    private float y;
    private final Paint paint = new Paint(SLIDE);
    private int color = -11581723;

    Burst() {
    }

    static void touch(View view, MotionEvent motionEvent) {
        if (view instanceof Switch) {
            if (motionEvent.getActionMasked() == 0) {
                float f = 20.0f * view.getResources().getDisplayMetrics().density;
                if (motionEvent.getX() >= ((float) view.getWidth()) / 2.0f || view.getLayoutDirection() != SLIDE) {
                    f = view.getWidth() - f;
                }
                show(view, f, view.getHeight() / 2.0f, 22, 1.1f, BUTTON);
                return;
            }
            return;
        }
        if (motionEvent.getActionMasked() == SLIDE) {
            show(view, motionEvent.getX(), motionEvent.getY(), 22, 1.2f, BUTTON);
        }
    }

    public static void show(View view, float f, float f2, int i, float f3, int i2) {
        long j;
        view.getLocationInWindow(new int[TRAIL]);
        Burst burst = new Burst();
        burst.root = view.getRootView();
        burst.d = view.getResources().getDisplayMetrics().density;
        burst.x = r0[BUTTON] + f;
        burst.y = r0[SLIDE] + f2;
        burst.count = i;
        burst.kind = i2;
        burst.size = f3;
        try {
            Field declaredField = view.getContext().getClass().getDeclaredField("accent");
            declaredField.setAccessible(true);
            burst.color = ((Integer) declaredField.get(view.getContext())).intValue();
        } catch (Exception e) {
        }
        int i3 = burst.color;
        burst.color = lighten(i3 & 255) | (-16777216) | (lighten((i3 >> 16) & 255) << 16) | (lighten((i3 >> 8) & 255) << 8);
        burst.root.getOverlay().add(burst);
        ValueAnimator ofFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        if (i2 == EMPTY) {
            j = 900;
        } else {
            j = i2 == TRAIL ? 450L : 700L;
        }
        ofFloat.setDuration(j);
        ofFloat.addUpdateListener(burst);
        ofFloat.start();
    }

    private static int lighten(int i) {
        return (((255 - i) * 30) / 100) + i;
    }

    static void attach(Context context, View view) {
        if (context.getSharedPreferences("ui", BUTTON).getBoolean("fx", true)) {
            if (view instanceof SeekBar) {
                view.setOnTouchListener(new Drag());
                view.setBackground(null);
                int i = (int) ((6.0f * view.getResources().getDisplayMetrics().density) + 0.5f);
                view.setPadding(i, view.getPaddingTop(), i, view.getPaddingBottom());
                return;
            }
            if (view instanceof ScrollView) {
                view.setOnTouchListener(new Empty());
            } else if (view instanceof Switch) {
                view.setBackground(null);
            }
        }
    }

    static final class Drag implements View.OnTouchListener {
        private long last;

        Drag() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int actionMasked = motionEvent.getActionMasked();
            long currentTimeMillis = System.currentTimeMillis();
            if (actionMasked == Burst.SLIDE || (actionMasked == Burst.TRAIL && currentTimeMillis - this.last > 110)) {
                this.last = currentTimeMillis;
                float paddingLeft = view.getPaddingLeft();
                Burst.show(view, Math.max(paddingLeft, Math.min(((view.getWidth() - paddingLeft) - view.getPaddingRight()) + paddingLeft, motionEvent.getX())), view.getHeight() / 2.0f, Burst.BUTTON, 1.0f, actionMasked == Burst.SLIDE ? Burst.SLIDE : Burst.TRAIL);
                return false;
            }
            return false;
        }
    }

    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
    public void onAnimationUpdate(ValueAnimator valueAnimator) {
        this.t = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        if (this.t >= 1.0f) {
            this.root.getOverlay().remove(this);
        }
        this.root.invalidate();
    }

    static final class Empty implements View.OnTouchListener {
        private long at;
        private float x;
        private float y;

        Empty() {
        }

        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int actionMasked = motionEvent.getActionMasked();
            if (actionMasked == 0) {
                this.x = motionEvent.getX();
                this.y = motionEvent.getY();
                this.at = System.currentTimeMillis();
            } else if (actionMasked == Burst.SLIDE) {
                float f = 10.0f * view.getResources().getDisplayMetrics().density;
                if (System.currentTimeMillis() - this.at < 350 && Math.abs(motionEvent.getX() - this.x) < f && Math.abs(motionEvent.getY() - this.y) < f) {
                    Burst.show(view, motionEvent.getX(), motionEvent.getY(), Burst.BUTTON, 1.0f, Burst.EMPTY);
                }
                this.at = 0L;
            }
            return false;
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        this.paint.setColor(this.color);
        this.paint.setStyle(Paint.Style.FILL);
        if (this.kind != SLIDE) {
            if (this.kind != TRAIL) {
                if (this.kind != EMPTY) {
                    firework(canvas);
                    return;
                } else {
                    water(canvas);
                    return;
                }
            }
            trail(canvas);
            return;
        }
        pulse(canvas);
    }

    private float eased() {
        return 1.0f - (((1.0f - this.t) * (1.0f - this.t)) * (1.0f - this.t));
    }

    private void pulse(Canvas canvas) {
        float eased = eased();
        for (int i = EMPTY; i >= SLIDE; i--) {
            this.paint.setAlpha((int) (45.0f * (1.0f - this.t)));
            canvas.drawCircle(this.x, this.y, (8.0f + (i * 7 * eased)) * this.d, this.paint);
        }
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(2.5f * this.d * (1.0f - this.t));
        this.paint.setAlpha((int) (255.0f * (1.0f - this.t)));
        canvas.drawCircle(this.x, this.y, ((eased * 28.0f) + 10.0f) * this.d, this.paint);
        this.paint.setStyle(Paint.Style.FILL);
    }

    private void trail(Canvas canvas) {
        this.paint.setAlpha((int) (200.0f * (1.0f - this.t)));
        int i = -1;
        while (true) {
            int i2 = i;
            if (i2 <= SLIDE) {
                canvas.drawCircle(this.x + (i2 * 9 * this.d * eased()), this.y - (((i2 == 0 ? 30 : 20) * this.d) * eased()), (i2 == 0 ? 3.5f : 2.5f) * this.d * (1.0f - this.t), this.paint);
                i = i2 + SLIDE;
            } else {
                return;
            }
        }
    }

    private void water(Canvas canvas) {
        float min = Math.min(1.0f, this.t / 0.5f);
        this.paint.setAlpha((int) (60.0f * (1.0f - min)));
        canvas.drawCircle(this.x, this.y, min * 30.0f * this.d, this.paint);
        this.paint.setStyle(Paint.Style.STROKE);
        for (int i = BUTTON; i < EMPTY; i += SLIDE) {
            float f = (this.t - (i * 0.18f)) / 0.64f;
            if (f > 0.0f && f < 1.0f) {
                this.paint.setStrokeWidth((2.5f - (i * 0.6f)) * this.d);
                this.paint.setAlpha((int) ((170 - (i * 40)) * (1.0f - f) * (1.0f - f)));
                canvas.drawCircle(this.x, this.y, (1.0f - ((1.0f - f) * (1.0f - f))) * 70.0f * this.d, this.paint);
            }
        }
        this.paint.setStyle(Paint.Style.FILL);
    }

    private void firework(Canvas canvas) {
        float f = 1.0f - this.t;
        float f2 = 1.0f - ((f * f) * f);
        float max = Math.max(0.0f, f2 - (0.22f * f));
        this.paint.setColor(this.color);
        int i = BUTTON;
        while (true) {
            int i2 = i;
            if (i2 < this.count) {
                float f3 = (i2 * 0.618034f) % 1.0f;
                double d = (((i2 + (f3 * 0.6d)) * 3.141592653589793d) * 2.0d) / this.count;
                float f4 = (26.0f + (30.0f * f3)) * this.d * this.size;
                float cos = (float) Math.cos(d);
                float sin = (float) Math.sin(d);
                float f5 = 14.0f * this.d * this.t * this.t * this.size;
                float f6 = this.x + (cos * f4 * f2);
                float f7 = this.y + (sin * f4 * f2) + f5;
                float f8 = (((1.0f - f3) * 1.6f) + 1.4f) * this.d * this.size * (1.0f - (this.t * 0.7f));
                this.paint.setAlpha((int) (255.0f * f));
                canvas.drawCircle(f6, f7, f8, this.paint);
                this.paint.setStrokeWidth(f8);
                this.paint.setAlpha((int) (130.0f * f));
                if (i2 % EMPTY == 0) {
                    float cos2 = this.x + (((float) Math.cos(0.3d + d)) * f4 * 1.5f * f2);
                    float sin2 = this.y + (((float) Math.sin(d + 0.3d)) * f4 * 1.5f * f2) + f5;
                    float sin3 = 4.0f * this.d * this.size * f * (0.6f + (0.4f * ((float) Math.sin((this.t * 22.0f) + i2))));
                    this.paint.setAlpha((int) (230.0f * f));
                    this.paint.setStrokeWidth(1.2f * this.d);
                    canvas.drawLine(cos2 - sin3, sin2, cos2 + sin3, sin2, this.paint);
                    canvas.drawLine(cos2, sin2 - sin3, cos2, sin2 + sin3, this.paint);
                    this.paint.setStrokeWidth(f8);
                    this.paint.setAlpha((int) (130.0f * f));
                }
                canvas.drawLine((cos * f4 * max) + this.x, this.y + (sin * f4 * max) + f5, f6, f7, this.paint);
                i = i2 + SLIDE;
            } else {
                return;
            }
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int i) {
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }
}
