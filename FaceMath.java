package com.attendrix.app.util;

import java.util.List;

public final class FaceMath {
    private FaceMath() {
    }

    public static float[] mean(List<float[]> samples) {
        if (samples == null || samples.isEmpty()) {
            throw new IllegalArgumentException("No face samples");
        }
        int length = samples.get(0).length;
        float[] accumulator = new float[length];
        for (float[] sample : samples) {
            if (sample.length != length) {
                throw new IllegalArgumentException("Face sample length mismatch");
            }
            for (int i = 0; i < length; i++) {
                accumulator[i] += sample[i];
            }
        }
        for (int i = 0; i < length; i++) {
            accumulator[i] /= samples.size();
        }
        return normalize(accumulator);
    }

    public static float[] normalize(float[] vector) {
        double sum = 0d;
        for (float value : vector) {
            sum += (double) value * value;
        }
        float[] out = new float[vector.length];
        if (sum <= 1e-12d) {
            return out;
        }
        float inverse = (float) (1d / Math.sqrt(sum));
        for (int i = 0; i < vector.length; i++) {
            out[i] = vector[i] * inverse;
        }
        return out;
    }

    public static float cosine(float[] left, float[] right) {
        if (left == null || right == null || left.length == 0 || left.length != right.length) {
            return 0f;
        }
        double dot = 0d;
        double leftNorm = 0d;
        double rightNorm = 0d;
        for (int i = 0; i < left.length; i++) {
            dot += left[i] * right[i];
            leftNorm += left[i] * left[i];
            rightNorm += right[i] * right[i];
        }
        if (leftNorm <= 1e-12d || rightNorm <= 1e-12d) {
            return 0f;
        }
        return (float) (dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm)));
    }

    public static void wipe(float[] vector) {
        if (vector == null) {
            return;
        }
        for (int i = 0; i < vector.length; i++) {
            vector[i] = 0f;
        }
    }
}
