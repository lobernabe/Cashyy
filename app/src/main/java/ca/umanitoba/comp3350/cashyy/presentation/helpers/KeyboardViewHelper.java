package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

public class KeyboardViewHelper {

    private KeyboardViewHelper() {

    }

    /**
     * Pads ScrollViews across all activities when the keyboard opens.
     */
    public static void setUpKeyboardScrollHandling(@NonNull Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                View contentRoot = activity.findViewById(android.R.id.content);
                if (contentRoot != null) {
                    contentRoot.post(() -> applyKeyboardInsetsToScrollViews(activity, contentRoot));
                }
            }

            @Override public void onActivityStarted(@NonNull Activity a) {}
            @Override public void onActivityResumed(@NonNull Activity a) {}
            @Override public void onActivityPaused(@NonNull Activity a) {}
            @Override public void onActivityStopped(@NonNull Activity a) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {}
            @Override public void onActivityDestroyed(@NonNull Activity a) {}
        });
    }

    private static void applyKeyboardInsetsToScrollViews(Activity activity, View root) {
        if (root instanceof ScrollView || root instanceof NestedScrollView) {
            ViewGroup scrollContainer = (ViewGroup) root;
            scrollContainer.setClipToPadding(false);

            final int initialLeft = scrollContainer.getPaddingLeft();
            final int initialTop = scrollContainer.getPaddingTop();
            final int initialRight = scrollContainer.getPaddingRight();
            final int initialBottom = scrollContainer.getPaddingBottom();

            ViewCompat.setOnApplyWindowInsetsListener(scrollContainer, (v, insets) -> {
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                int keyboardHeight = Math.max(0, ime.bottom - systemBars.bottom);

                v.setPadding(
                        initialLeft,
                        initialTop,
                        initialRight,
                        initialBottom + keyboardHeight
                );

                if (keyboardHeight > 0) {
                    v.post(() -> scrollFocusedViewAboveKeyboard(activity, scrollContainer, ime.bottom));
                }

                return insets;
            });

            scrollContainer.getViewTreeObserver().addOnGlobalFocusChangeListener((oldFocus, newFocus) -> {
                if (newFocus != null && isDescendantOf(newFocus, scrollContainer)) {
                    WindowInsetsCompat rootInsets = ViewCompat.getRootWindowInsets(scrollContainer);
                    int imeBottom = rootInsets != null
                            ? rootInsets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                            : 0;
                    if (imeBottom > 0) {
                        scrollContainer.post(() ->
                                scrollFocusedViewAboveKeyboard(activity, scrollContainer, imeBottom));
                    }
                }
            });

            return;
        }

        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyKeyboardInsetsToScrollViews(activity, group.getChildAt(i));
            }
        }
    }

    private static void scrollFocusedViewAboveKeyboard(Activity activity, ViewGroup scrollContainer, int imeBottom) {
        View focused = activity.getCurrentFocus();
        if (focused == null || !isDescendantOf(focused, scrollContainer)) {
            return;
        }

        int[] focusedLocation = new int[2];
        focused.getLocationOnScreen(focusedLocation);
        int focusedBottomOnScreen = focusedLocation[1] + focused.getHeight();

        int screenHeight = scrollContainer.getRootView().getHeight();
        int keyboardTopOnScreen = screenHeight - imeBottom;

        int marginPx = (int) (24 * scrollContainer.getResources().getDisplayMetrics().density);
        int overlap = (focusedBottomOnScreen + marginPx) - keyboardTopOnScreen;

        if (overlap > 0) {
            if (scrollContainer instanceof ScrollView) {
                ((ScrollView) scrollContainer).smoothScrollBy(0, overlap);
            } else if (scrollContainer instanceof NestedScrollView) {
                ((NestedScrollView) scrollContainer).smoothScrollBy(0, overlap);
            }
        }
    }

    private static boolean isDescendantOf(View child, ViewGroup parent) {
        ViewParent current = child.getParent();
        while (current != null) {
            if (current == parent) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }
}