// SPDX-License-Identifier: GPL-3.0-or-later
package org.freedesktop.monado.openxr_runtime;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;

/**
 * System actions for the bare-hand CF20 gesture shortcuts.
 *
 * <p>The virtual CF20 exposes the physical Huawei inputs (volume up/down, home, back), but no
 * OpenXR runtime component reacts to volume or home clicks. These helpers give the thumb and
 * ILoveYou gestures a visible effect on the phone itself.
 */
public final class Cv10HandActions {
    private static final String TAG = "CV10HandActions";

    private Cv10HandActions() {}

    private static Context applicationContext() {
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object application = activityThread.getMethod("currentApplication").invoke(null);
            if (application instanceof Context) return (Context) application;
        } catch (Throwable error) {
            Log.w(TAG, "application context unavailable", error);
        }
        return null;
    }

    /** Raises (direction > 0) or lowers the media volume by one step. */
    public static void adjustVolume(int direction) {
        Context context = applicationContext();
        if (context == null) return;
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) return;
        try {
            int step = direction > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER;
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, step, AudioManager.FLAG_SHOW_UI);
        } catch (Throwable error) {
            Log.w(TAG, "volume adjust failed", error);
        }
    }

    /** Leaves the current VR app and opens the Android home screen. */
    public static boolean goHome() {
        Context context = applicationContext();
        if (context == null) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_HOME);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable error) {
            Log.w(TAG, "home intent failed", error);
            return false;
        }
    }
}
