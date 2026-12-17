package com.attendrix.app.util;

public final class FaceGeometry {
    public static final int VECTOR_LENGTH = 12;

    public static final class Point {
        public final float x;
        public final float y;

        public Point(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private FaceGeometry() {
    }

    public static float[] vector(
            Point leftEye,
            Point rightEye,
            Point nose,
            Point mouthLeft,
            Point mouthRight,
            Point mouthBottom,
            Point leftCheek,
            Point rightCheek) {
        if (leftEye == null || rightEye == null) {
            return null;
        }
        float iod = distance(leftEye, rightEye);
        if (iod < 8f) {
            return null;
        }
        float originX = (leftEye.x + rightEye.x) / 2f;
        float originY = (leftEye.y + rightEye.y) / 2f;
        Point[] points = new Point[] {nose, mouthLeft, mouthRight, mouthBottom, leftCheek, rightCheek};
        float[] vector = new float[VECTOR_LENGTH];
        for (int i = 0; i < points.length; i++) {
            if (points[i] == null) {
                return null;
            }
            vector[i * 2] = (points[i].x - originX) / iod;
            vector[i * 2 + 1] = (points[i].y - originY) / iod;
        }
        return vector;
    }

    public static float distance(Point first, Point second) {
        return (float) Math.hypot(first.x - second.x, first.y - second.y);
    }
}
