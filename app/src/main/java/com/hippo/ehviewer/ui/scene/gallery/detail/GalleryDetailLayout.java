package com.hippo.ehviewer.ui.scene.gallery.detail;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;

import com.hippo.ehviewer.R;

/** Handles back gestures only within the gallery detail scene. */
public final class GalleryDetailLayout extends FrameLayout {
    private final int touchSlop;
    private final float swipeDistance;
    private Runnable onSwipeBack;
    private float downX;
    private float downY;
    private boolean tracking;

    public GalleryDetailLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        swipeDistance = 56 * getResources().getDisplayMetrics().density;
    }

    public void setOnSwipeBackListener(Runnable listener) {
        onSwipeBack = listener;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                tracking = onSwipeBack != null && downX < getWidth() / 3f && !canScrollActionsRight();
                break;
            case MotionEvent.ACTION_MOVE:
                return isRightSwipe(event);
            default:
                tracking = false;
        }
        return false;
    }

    private boolean isRightSwipe(MotionEvent event) {
        float dx = event.getX() - downX;
        float dy = Math.abs(event.getY() - downY);
        if (!tracking || Math.max(Math.abs(dx), dy) <= touchSlop) {
            return false;
        }
        // Once the user starts scrolling vertically, never steal that gesture.
        tracking = dx > 1.5f * dy;
        return tracking;
    }

    // Let a partially scrolled action strip move back to its start first.
    private boolean canScrollActionsRight() {
        View actions = findViewById(R.id.actions_scroll_view);
        if (actions == null || !actions.canScrollHorizontally(-1)) {
            return false;
        }
        Rect bounds = new Rect();
        actions.getDrawingRect(bounds);
        offsetDescendantRectToMyCoords(actions, bounds);
        return bounds.contains((int) downX, (int) downY);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!tracking) {
            return super.onTouchEvent(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                // This layout also receives gestures starting on empty space.
                isRightSwipe(event);
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                break;
            case MotionEvent.ACTION_UP:
                if (event.getX() - downX >= swipeDistance && isRightSwipe(event)) {
                    onSwipeBack.run();
                }
                tracking = false;
                break;
        }
        return true;
    }
}
