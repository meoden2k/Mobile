package com.example.midterm;

import android.view.MotionEvent;

final class MapGestures {
    interface Listener {
        void onViewportChanged();
        void onMapTap(float worldX, float worldY);
    }

    private static final int NO_POINTER = -1;
    private static final float MIN_SPAN = 1f;

    private final MapViewport viewport;
    private final Listener listener;
    private final float touchSlop;

    private int primaryId = NO_POINTER;
    private int secondaryId = NO_POINTER;
    private boolean canTap;
    private float lastX;
    private float lastY;
    private float lastSpan;

    MapGestures(MapViewport viewport, Listener listener, float touchSlop) {
        this.viewport = viewport;
        this.listener = listener;
        this.touchSlop = touchSlop;
    }

    boolean handle(MotionEvent event, float frameX, float frameY, float frameScale) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            lastX = (event.getX() - frameX) / frameScale;
            lastY = (event.getY() - frameY) / frameScale;
            reset();
            if (!viewport.contains(lastX, lastY)) {
                return false;
            }
            primaryId = event.getPointerId(0);
            canTap = true;
            return true;
        }
        if (primaryId == NO_POINTER) {
            return false;
        }

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_POINTER_DOWN:
                canTap = false;
                if (secondaryId == NO_POINTER) {
                    secondaryId = event.getPointerId(event.getActionIndex());
                    updatePosition(event, frameX, frameY, frameScale, false);
                }
                break;
            case MotionEvent.ACTION_MOVE:
                updatePosition(event, frameX, frameY, frameScale, true);
                break;
            case MotionEvent.ACTION_POINTER_UP:
                switchPointers(event, frameX, frameY, frameScale);
                break;
            case MotionEvent.ACTION_UP:
                float x = (event.getX() - frameX) / frameScale;
                float y = (event.getY() - frameY) / frameScale;
                boolean tapped = canTap && isWithinSlop(x, y, frameScale)
                        && viewport.contains(x, y);
                reset();
                if (tapped) {
                    listener.onMapTap(viewport.worldX(x), viewport.worldY(y));
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                reset();
                break;
            default:
                break;
        }
        return true;
    }

    void reset() {
        primaryId = NO_POINTER;
        secondaryId = NO_POINTER;
        canTap = false;
    }

    private void switchPointers(MotionEvent event, float frameX, float frameY, float frameScale) {
        int leavingIndex = event.getActionIndex();
        int leavingId = event.getPointerId(leavingIndex);
        if (leavingId != primaryId && leavingId != secondaryId) {
            return;
        }
        if (leavingId == primaryId) {
            primaryId = secondaryId;
        }
        secondaryId = NO_POINTER;
        for (int index = 0; index < event.getPointerCount(); index++) {
            int id = event.getPointerId(index);
            if (index != leavingIndex && id != primaryId) {
                secondaryId = id;
                break;
            }
        }
        // Re-anchor when a finger leaves so the remaining finger can pan without a jump.
        updatePosition(event, frameX, frameY, frameScale, false);
    }

    private void updatePosition(MotionEvent event, float frameX, float frameY, float frameScale,
                                boolean move) {
        int primary = event.findPointerIndex(primaryId);
        if (primary < 0) {
            return;
        }
        float x = (event.getX(primary) - frameX) / frameScale;
        float y = (event.getY(primary) - frameY) / frameScale;
        int secondary = secondaryId == NO_POINTER ? -1 : event.findPointerIndex(secondaryId);
        if (secondary >= 0) {
            float secondX = (event.getX(secondary) - frameX) / frameScale;
            float secondY = (event.getY(secondary) - frameY) / frameScale;
            float span = Math.max(MIN_SPAN, (float) Math.hypot(secondX - x, secondY - y));
            float centerX = (x + secondX) / 2f;
            float centerY = (y + secondY) / 2f;
            if (move && viewport.zoom(lastX, lastY, centerX, centerY, span / lastSpan)) {
                listener.onViewportChanged();
            }
            lastSpan = span;
            lastX = centerX;
            lastY = centerY;
            return;
        }
        if (move && canTap && isWithinSlop(x, y, frameScale)) {
            return;
        }
        if (move) {
            canTap = false;
            if (viewport.pan(x - lastX, y - lastY)) {
                listener.onViewportChanged();
            }
        }
        lastX = x;
        lastY = y;
    }

    private boolean isWithinSlop(float x, float y, float frameScale) {
        float dx = (x - lastX) * frameScale;
        float dy = (y - lastY) * frameScale;
        return dx * dx + dy * dy <= touchSlop * touchSlop;
    }
}
