package com.wobble.homebounce;

import android.view.ViewGroup;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class RangeHook extends XC_MethodHook {
    public static void install(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            XposedHelpers.findAndHookMethod("com.honeyspace.ui.common.FastRecyclerView", loadPackageParam.classLoader, "getVisibleChildrenRange", new Object[]{new RangeHook()});
            XposedBridge.log("HomeBounce: sayfa araligi hook tamam");
        } catch (Throwable th) {
            XposedBridge.log(th);
        }
    }

    protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
        try {
            int childCount = ((ViewGroup) methodHookParam.thisObject).getChildCount() - 1;
            Object result = methodHookParam.getResult();
            Object[] objArr = new Object[0];
            int intValue = ((Integer) XposedHelpers.callMethod(result, "getFirst", objArr)).intValue();
            int intValue2 = ((Integer) XposedHelpers.callMethod(result, "getLast", objArr)).intValue();
            if (intValue <= intValue2) {
                methodHookParam.setResult(XposedHelpers.newInstance(result.getClass(), new Object[]{Integer.valueOf(Math.max(intValue - 1, 0)), Integer.valueOf(Math.min(intValue2 + 1, childCount))}));
            }
        } catch (Throwable th) {
            XposedBridge.log(th);
        }
    }
}
