package com.tocarepo.foldableorientationlandscape;

import android.app.Activity;
import android.content.ComponentCallbacks;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import android.view.WindowMetrics;

// Display size detection adapted from tocaRepo/extension-foldable-orientation v1.1.
// See LICENSE.
public final class AndroidOrientation implements ComponentCallbacks, DisplayManager.DisplayListener {
    private static final int MIN_LARGE_DISPLAY_DP = 600;

    // The controller and its listeners are managed on the Android UI thread.
    private static AndroidOrientation current;
    private final Activity activity;
    private final DisplayManager displays;

    private AndroidOrientation(Activity activity) {
        this.activity = activity;
        displays = activity.getSystemService(DisplayManager.class);
    }

    public static void attach(Activity activity) {
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (current == null || current.activity != activity) {
                if (current != null) {
                    current.stop();
                }
                current = new AndroidOrientation(activity);
                activity.registerComponentCallbacks(current);
                if (current.displays != null) {
                    current.displays.registerDisplayListener(current, null);
                }
            }
            current.refresh();
        });
    }

    public static void detach(Activity activity) {
        activity.runOnUiThread(() -> {
            if (current != null && current.activity == activity) {
                current.stop();
                current = null;
            }
        });
    }

    private void stop() {
        activity.unregisterComponentCallbacks(this);
        if (displays != null) {
            displays.unregisterDisplayListener(this);
        }
    }

    private void refresh() {
        if (this != current || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        int orientation = shortSideDp() >= MIN_LARGE_DISPLAY_DP
                ? ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                : ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE;
        if (activity.getRequestedOrientation() != orientation) {
            try {
                activity.setRequestedOrientation(orientation);
            } catch (IllegalStateException exception) {
                Log.w("FoldableLandscape", "Android declined the orientation request", exception);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private float shortSideDp() {
        WindowManager windowManager = activity.getWindowManager();
        if (windowManager == null) {
            return 0;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Maximum bounds keep the display orientation policy stable in split-screen.
            WindowMetrics metrics = windowManager.getMaximumWindowMetrics();
            Rect bounds = metrics.getBounds();
            float density = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                    ? metrics.getDensity()
                    : activity.getResources().getDisplayMetrics().density;
            return density > 0 ? Math.min(bounds.width(), bounds.height()) / density : 0;
        }

        Display display = windowManager.getDefaultDisplay();
        if (display == null || !display.isValid()) {
            return 0;
        }
        DisplayMetrics metrics = new DisplayMetrics();
        display.getRealMetrics(metrics);
        return metrics.density > 0 ? Math.min(metrics.widthPixels, metrics.heightPixels) / metrics.density : 0;
    }

    @Override
    public void onConfigurationChanged(Configuration configuration) {
        refresh();
    }

    @Override
    public void onLowMemory() {
    }

    @Override
    public void onDisplayAdded(int displayId) {
        refresh();
    }

    @Override
    public void onDisplayChanged(int displayId) {
        refresh();
    }

    @Override
    public void onDisplayRemoved(int displayId) {
        refresh();
    }
}
