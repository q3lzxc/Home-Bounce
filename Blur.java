package com.wobble.homebounce;

import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import java.util.WeakHashMap;

final class Blur {
    static final Object[] FX = new Object[49];
    static final WeakHashMap LAST = new WeakHashMap();

    static void set(View view, float f) {
        if (Build.VERSION.SDK_INT >= 31) {
            int min = ((Math.min(48, Math.round(2.0f * f)) + 1) / 3) * 3;
            WeakHashMap weakHashMap = LAST;
            Integer num = (Integer) weakHashMap.get(view);
            if (min != (num == null ? 0 : num.intValue())) {
                if (min == 0) {
                    view.setRenderEffect(null);
                    weakHashMap.remove(view);
                    return;
                }
                Object[] objArr = FX;
                RenderEffect renderEffect = (RenderEffect) objArr[min];
                if (renderEffect == null) {
                    renderEffect = RenderEffect.createBlurEffect(min / 2.0f, 0.0f, Shader.TileMode.DECAL);
                    objArr[min] = renderEffect;
                }
                view.setRenderEffect(renderEffect);
                weakHashMap.put(view, Integer.valueOf(min));
            }
        }
    }
}
