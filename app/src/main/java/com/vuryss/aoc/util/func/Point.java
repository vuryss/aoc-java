package com.vuryss.aoc.util.func;

public record Point(long x, long y) {
    public Point minus(Point p) {
        return new Point(x - p.x, y - p.y);
    }

    public Point plus(Point p) {
        return new Point(x + p.x, y + p.y);
    }

    @SuppressWarnings("SuspiciousNameCombination")
    public Point transpose() {
        return new Point(y, x);
    }

    @SuppressWarnings("SuspiciousNameCombination")
    public Point rotate() {
        return new Point(-y, x);
    }
    public Point flipHorizontal() {
        return new Point(-x, y);
    }
}
