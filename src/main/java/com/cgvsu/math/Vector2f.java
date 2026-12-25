package com.cgvsu.math;

public class Vector2f {
    private static final float EPS = 1e-7f;

    private final float x;
    private final float y;

    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public boolean equals(Vector2f other) {
        if (other == null) {
            return false;
        }
        return Math.abs(x - other.x) < EPS && Math.abs(y - other.y) < EPS;
    }
}
