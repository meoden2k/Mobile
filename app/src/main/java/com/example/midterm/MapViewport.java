package com.example.midterm;

final class MapViewport {
    static final float MAX_SCALE = 4f;

    final float left;
    final float top;
    final float right;
    final float bottom;

    private float scale = 1f;
    private float offsetX;
    private float offsetY;

    MapViewport(float left, float top, float right, float bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    boolean contains(float x, float y) {
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    float scale() {
        return scale;
    }

    float offsetX() {
        return offsetX;
    }

    float offsetY() {
        return offsetY;
    }

    float worldX(float x) {
        return (x - offsetX) / scale;
    }

    float worldY(float y) {
        return (y - offsetY) / scale;
    }

    boolean pan(float dx, float dy) {
        return apply(scale, offsetX + dx, offsetY + dy);
    }

    boolean zoom(float fromX, float fromY, float toX, float toY, float factor) {
        float newScale = clamp(scale * factor, 1f, MAX_SCALE);
        return apply(newScale, toX - worldX(fromX) * newScale,
                toY - worldY(fromY) * newScale);
    }

    void centerOn(float worldX, float worldY, float minimumScale) {
        float newScale = Math.max(scale, clamp(minimumScale, 1f, MAX_SCALE));
        apply(newScale, (left + right) / 2f - worldX * newScale,
                (top + bottom) / 2f - worldY * newScale);
    }

    void resetStep(float startScale, float startX, float startY, float progress) {
        float remaining = 1f - progress;
        apply(1f + (startScale - 1f) * remaining, startX * remaining, startY * remaining);
    }

    private boolean apply(float newScale, float x, float y) {
        // Constrain the transformed map so it always covers the visible viewport.
        float newX = clamp(x, right * (1f - newScale), left * (1f - newScale));
        float newY = clamp(y, bottom * (1f - newScale), top * (1f - newScale));
        if (newScale == scale && newX == offsetX && newY == offsetY) {
            return false;
        }
        scale = newScale;
        offsetX = newX;
        offsetY = newY;
        return true;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(value, max));
    }
}
