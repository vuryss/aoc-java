package com.vuryss.aoc.util.func;

import com.vuryss.aoc.util.Direction;
import io.vavr.collection.HashSet;
import io.vavr.collection.Set;

public record Point(long x, long y) {
    public Set<Point> adjacent() {
        return HashSet.of(
                up(),
                left(),
                down(),
                right()
        );
    }

    // Directional movement methods (grouped for readability)
    public Point north() { return north(1); }
    public Point north(long distance) { return new Point(x, y - distance); }

    public Point east() { return east(1); }
    public Point east(long distance) { return new Point(x + distance, y); }

    public Point south() { return south(1); }
    public Point south(long distance) { return new Point(x, y + distance); }

    public Point west() { return west(1); }
    public Point west(long distance) { return new Point(x - distance, y); }

    public Point right() { return right(1); }
    public Point right(long distance) { return new Point(x + distance, y); }

    public Point left() { return left(1); }
    public Point left(long distance) { return new Point(x - distance, y); }

    public Point up() { return up(1); }
    public Point up(long distance) { return new Point(x, y - distance); }

    public Point down() { return down(1); }
    public Point down(long distance) { return new Point(x, y + distance); }

    public Point move(Direction direction) {
        return move(direction, 1);
    }

    public Point move(Direction direction, long distance) {
        return switch (direction) {
            case U -> up(distance);
            case D -> down(distance);
            case L -> left(distance);
            case R -> right(distance);
        };
    }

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
