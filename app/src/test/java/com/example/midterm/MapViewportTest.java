package com.example.midterm;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MapViewportTest {
    private static final float EPSILON = .001f;

    @Test
    public void pinchKeepsOriginalWorldPointUnderMovingFocus() {
        MapViewport viewport = new MapViewport(14f, 78f, 340f, 393f);
        viewport.zoom(150f, 200f, 170f, 224f, 2f);

        assertEquals(2f, viewport.scale(), EPSILON);
        assertEquals(150f, viewport.worldX(170f), EPSILON);
        assertEquals(200f, viewport.worldY(224f), EPSILON);
        viewport.pan(19f, -11f);
        assertEquals(150f, viewport.worldX(189f), EPSILON);
        assertEquals(200f, viewport.worldY(213f), EPSILON);
    }

    @Test
    public void limitsZoomAndKeepsMapWithinPanBounds() {
        MapViewport viewport = new MapViewport(14f, 78f, 340f, 393f);
        assertFalse(viewport.pan(100f, 100f));
        viewport.zoom(170f, 220f, 170f, 220f, 12f);
        assertEquals(MapViewport.MAX_SCALE, viewport.scale(), EPSILON);

        viewport.pan(10000f, 10000f);
        assertEquals(viewport.left, viewport.worldX(viewport.left), EPSILON);
        assertEquals(viewport.top, viewport.worldY(viewport.top), EPSILON);
        viewport.pan(-10000f, -10000f);
        assertEquals(viewport.right, viewport.worldX(viewport.right), EPSILON);
        assertEquals(viewport.bottom, viewport.worldY(viewport.bottom), EPSILON);
        viewport.zoom(170f, 220f, 170f, 220f, .1f);
        assertEquals(1f, viewport.scale(), EPSILON);
        assertEquals(0f, viewport.offsetX(), EPSILON);
        assertEquals(0f, viewport.offsetY(), EPSILON);
    }

    @Test
    public void landscapeZoomCentersTheMapAndLetsUsersReachEveryRow() {
        MapViewport viewport = new MapViewport(14f, 78f, 340f, 393f);
        viewport.setExtraWidth(1000f);
        viewport.showLandscape(263f);

        assertEquals(3f, viewport.scale(), EPSILON);
        assertEquals(177f, viewport.worldX((viewport.left + viewport.right) / 2f), EPSILON);
        assertEquals(263f, viewport.worldY((viewport.top + viewport.bottom) / 2f), EPSILON);
        assertFalse(viewport.pan(50f, 0f));
        assertTrue(viewport.pan(0f, 10000f));
        assertEquals(78f, viewport.worldY(viewport.top), EPSILON);
        assertTrue(viewport.pan(0f, -10000f));
        assertEquals(393f, viewport.worldY(viewport.bottom), EPSILON);

        viewport.resetStep(viewport.scale(), viewport.offsetX(), viewport.offsetY(), 1f);
        assertEquals(1f, viewport.scale(), EPSILON);
        assertEquals(0f, viewport.offsetX(), EPSILON);
        assertEquals(0f, viewport.offsetY(), EPSILON);
    }
}
