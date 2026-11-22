package ca.umanitoba.comp3350.cashyy.presentation;

import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Applies updated system-bar insets relative to the layout's original padding.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /**
     * Sets the activity layout and applies system-bar insets to its padded
     * root.
     *
     * @param layoutResource the layout to inflate
     * @param rootId the ID of the view that receives the insets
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
