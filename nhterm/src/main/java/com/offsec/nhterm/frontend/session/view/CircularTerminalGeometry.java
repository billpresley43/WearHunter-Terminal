package com.offsec.nhterm.frontend.session.view;

/**
 * Calculates safe character capacity inside a circular display.
 * Independent of the terminal emulator and Android UI.
 */
final class CircularTerminalGeometry {

    private final float centerX;
    private final float centerY;
    private final float radius;

    CircularTerminalGeometry(
            float centerX,
            float centerY,
            float radius,
            float edgePadding) {

        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = Math.max(0f, radius - edgePadding);
    }

    float halfWidth(float rowTop, float rowBottom) {

        float distance = Math.max(
                Math.abs(rowTop - centerY),
                Math.abs(rowBottom - centerY));

        if (distance >= radius) return 0f;

        return (float) Math.sqrt(
                radius * radius - distance * distance);
    }

    float left(float rowTop, float rowBottom) {
        return centerX - halfWidth(rowTop, rowBottom);
    }

    float right(float rowTop, float rowBottom) {
        return centerX + halfWidth(rowTop, rowBottom);
    }

    int columns(
            float rowTop,
            float rowBottom,
            float characterWidth) {

        if (characterWidth <= 0f) return 0;

        return (int) Math.floor(
                (2f * halfWidth(rowTop, rowBottom))
                / characterWidth);
    }
}
