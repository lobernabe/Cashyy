package ca.umanitoba.comp3350.cashyy.presentation;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Applies system-bar insets once, preserving the layout's original padding. */
public abstract class BaseActivity extends AppCompatActivity {
    /**
     * Initializes the activity layout with shared edge-to-edge inset handling.
     */
    protected void setScreen(int layoutResource, int rootId) {
        EdgeToEdge.enable(this);
        setContentView(layoutResource);
        View root = findViewById(rootId);
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, insets) -> {
                    Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    view.setPadding(
                            left + bars.left,
                            top + bars.top,
                            right + bars.right,
                            bottom + bars.bottom);
                    return insets;
                });
    }
}
