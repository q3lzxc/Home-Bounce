package com.wobble.homebounce;

import android.app.Application;
import android.appwidget.AppWidgetHostView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ScrollView;
import com.wobble.homebounce.Fx;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.WeakHashMap;

public class Hook implements IXposedHookLoadPackage {
    static final WeakHashMap MAP = new WeakHashMap();
    static final WeakHashMap<View, Stair> SKIP = new WeakHashMap<>();
    static XSharedPreferences prefs;

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        if ("com.sec.android.app.launcher".equals(loadPackageParam.packageName)) {
            prefs = new XSharedPreferences("com.wobble.homebounce", "settings");
            XposedBridge.log("HomeBounce: v15 yuklendi");
            RangeHook.install(loadPackageParam);
            try {
                XposedHelpers.findAndHookMethod(Application.class, "onCreate", new Object[]{new XC_MethodHook() {
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            Config.attach((Application) methodHookParam.thisObject);
                        } catch (Throwable th) {
                            XposedBridge.log(th);
                        }
                    }
                }});
            } catch (Throwable th) {
                XposedBridge.log(th);
            }
            try {
                XposedHelpers.findAndHookMethod(View.class, "onScrollChanged", new Object[]{Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, new XC_MethodHook() {
                    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            int intValue = ((Integer) methodHookParam.args[0]).intValue() - ((Integer) methodHookParam.args[2]).intValue();
                            if (intValue != 0) {
                                Object obj = methodHookParam.thisObject;
                                if (obj instanceof ViewGroup) {
                                    View view = (View) obj;
                                    if (!Hook.MAP.containsKey(view)) {
                                        if (Hook.SKIP.containsKey(view)) {
                                            return;
                                        }
                                        if (!Hook.isTarget(view)) {
                                            Hook.SKIP.put(view, Boolean.TRUE);
                                            return;
                                        }
                                    }
                                    Stair stair = (Stair) Hook.MAP.get(view);
                                    if (stair == null) {
                                        Stair stair2 = new Stair((ViewGroup) view);
                                        StringBuilder sb = new StringBuilder("HomeBounce: hedef ");
                                        for (Object obj2 = view; obj2 instanceof View; obj2 = ((View) obj2).getParent()) {
                                            sb.append(obj2.getClass().getName()).append(" < ");
                                        }
                                        XposedBridge.log(sb.toString());
                                        Hook.MAP.put(view, stair2);
                                        stair = stair2;
                                    }
                                    stair.onScroll(intValue);
                                }
                            }
                        } catch (Throwable th2) {
                            XposedBridge.log(th2);
                        }
                    }
                }});
            } catch (Throwable th2) {
                XposedBridge.log(th2);
            }
        }
    }

    static boolean isTarget(View view) {
        String trim = Config.getString("target", "").trim();
        if (!trim.isEmpty()) {
            return view.getClass().getName().contains(trim);
        }
        if ((view instanceof AbsListView) || (view instanceof ScrollView)) {
            return false;
        }
        int i = view.getResources().getDisplayMetrics().widthPixels;
        if (((ViewGroup) view).getChildCount() < 2 || view.getWidth() < i * 0.8f) {
            return false;
        }
        return !inRecents(view);
    }

    static boolean inRecents(View view) {
        for (Object obj = view; obj instanceof View; obj = ((View) obj).getParent()) {
            if (obj.getClass().getName().contains(".tasklist.")) {
                return true;
            }
        }
        return false;
    }

    static class Stair implements Runnable {
        private static final HashMap<Class<?>, Boolean> NAMED = new HashMap<>();
        private boolean moving;
        private final WeakReference<ViewGroup> ref;
        private boolean running;
        private final Fx fx = new Fx();
        private final ArrayList<View> items = new ArrayList<>();
        private final ArrayList<Integer> tops = new ArrayList<>();
        private final ArrayList<Integer> rows = new ArrayList<>();
        private final int[] loc = new int[2];

        Stair(ViewGroup viewGroup) {
            this.ref = new WeakReference<>(viewGroup);
        }

        void onScroll(int i) {
            ViewGroup viewGroup = this.ref.get();
            if (viewGroup != null) {
                if (i != 0) {
                    this.fx.dir = Math.signum(i);
                }
                this.fx.noteScroll(i);
                if (this.running && System.nanoTime() - this.fx.last > 500000000) {
                    viewGroup.removeCallbacks(this);
                    this.running = false;
                }
                if (!this.running) {
                    if (0 == 0) {
                        Config.refresh(viewGroup.getContext());
                    }
                    this.fx.enabled = Config.getBoolean("enabled", true);
                    this.fx.load(new Fx.Prefs() {
                        @Override // com.wobble.homebounce.Fx.Prefs
                        public int get(String str, int i2) {
                            return Config.getInt(str, i2);
                        }
                    });
                }
                if (Config.dirty) {
                    Config.dirty = false;
                    Fx fx = this.fx;
                    fx.enabled = Config.getBoolean("enabled", true);
                    fx.load(new Fx.Prefs() {
                        @Override // com.wobble.homebounce.Fx.Prefs
                        public int get(String str, int i2) {
                            return Config.getInt(str, i2);
                        }
                    });
                }
                if (this.fx.enabled) {
                    this.fx.push(Math.max(-150, Math.min(150, i)), viewGroup.getWidth() * this.fx.range);
                    if (!this.running) {
                        this.running = true;
                        this.fx.last = System.nanoTime();
                        viewGroup.postOnAnimation(this);
                    }
                }
            }
        }

        @Override // java.lang.Runnable
        public void run() {
            ViewGroup viewGroup = this.ref.get();
            if (viewGroup != null) {
                boolean step = this.fx.step();
                try {
                    apply(viewGroup);
                    if (this.moving) {
                        step = false;
                    }
                } catch (Throwable th) {
                    XposedBridge.log(th);
                    step = true;
                }
                if (!step) {
                    viewGroup.postOnAnimation(this);
                } else {
                    this.running = false;
                }
            }
        }

        private void apply(ViewGroup viewGroup) {
            this.moving = false;
            int childCount = viewGroup.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View childAt = viewGroup.getChildAt(i);
                if ((childAt instanceof ViewGroup) && childAt.getHeight() != 0) {
                    ViewGroup viewGroup2 = (ViewGroup) childAt;
                    int[] iArr = this.loc;
                    viewGroup2.getLocationOnScreen(iArr);
                    int i2 = iArr[0];
                    float f = i2;
                    float abs = Math.abs(i2);
                    float width = viewGroup2.getWidth();
                    viewGroup2.setClipChildren(false);
                    viewGroup.setClipChildren(false);
                    float f2 = abs / width;
                    if (f2 >= 0.002f && f2 <= 0.998f) {
                        this.moving = true;
                    }
                    Fx fx = this.fx;
                    float f3 = fx.dir * f;
                    fx.tmul = Fx.ease(viewGroup2, 1.0f);
                    this.items.clear();
                    this.tops.clear();
                    int childCount2 = viewGroup2.getChildCount();
                    for (int i3 = 0; i3 < childCount2; i3++) {
                        View childAt2 = viewGroup2.getChildAt(i3);
                        if ((childAt2 instanceof ViewGroup) && ((ViewGroup) childAt2).getChildCount() > 0 && !isWidget(childAt2)) {
                            ViewGroup viewGroup3 = (ViewGroup) childAt2;
                            viewGroup3.setClipChildren(false);
                            int top = viewGroup3.getTop();
                            int childCount3 = viewGroup3.getChildCount();
                            for (int i4 = 0; i4 < childCount3; i4++) {
                                move(viewGroup3.getChildAt(i4), top, viewGroup2);
                            }
                        } else {
                            move(childAt2, 0, viewGroup2);
                        }
                    }
                    arrange(viewGroup2);
                }
            }
        }

        private void arrange(View view) {
            this.rows.clear();
            this.rows.addAll(this.tops);
            Collections.sort(this.rows);
            int height = view.getHeight() / 20;
            for (int size = this.rows.size() - 1; size > 0; size--) {
                if (this.rows.get(size).intValue() - this.rows.get(size - 1).intValue() <= height) {
                    this.rows.remove(size);
                }
            }
            for (int i = 0; i < this.items.size(); i++) {
                int i2 = 0;
                while (i2 + 1 < this.rows.size() && this.tops.get(i).intValue() >= this.rows.get(i2 + 1).intValue()) {
                    i2++;
                }
                this.fx.transform(this.items.get(i), i2, this.rows.size(), view.getWidth());
            }
        }

        private static boolean isWidget(View view) {
            if (view instanceof AppWidgetHostView) {
                return true;
            }
            Boolean bool = NAMED.get(view.getClass());
            if (bool == null) {
                String name = view.getClass().getName();
                bool = Boolean.valueOf(name.contains("Widget") && !name.contains("Container"));
                NAMED.put(view.getClass(), bool);
            }
            return bool.booleanValue();
        }

        private static boolean holdsWidget(View view, int i) {
            if (view instanceof AppWidgetHostView) {
                return true;
            }
            if (i >= 6 || !(view instanceof ViewGroup)) {
                return false;
            }
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                if (holdsWidget(viewGroup.getChildAt(i2), i + 1)) {
                    return true;
                }
            }
            return false;
        }

        private void move(View view, int i, View view2) {
            if (!this.fx.widgets && (isWidget(view) || holdsWidget(view, 0))) {
                boolean z = ((float) view.getWidth()) >= ((float) view2.getWidth()) * 0.95f && ((float) view.getHeight()) >= ((float) view2.getHeight()) * 0.8f;
                view.setTranslationX(0.0f);
                if (z && !(view instanceof AppWidgetHostView) && (view instanceof ViewGroup)) {
                    ViewGroup viewGroup = (ViewGroup) view;
                    int childCount = viewGroup.getChildCount();
                    for (int i2 = 0; i2 < childCount; i2++) {
                        move(viewGroup.getChildAt(i2), view.getTop() + i, view2);
                    }
                    return;
                }
                return;
            }
            this.items.add(view);
            this.tops.add(Integer.valueOf(view.getTop() + i));
        }
    }
}
