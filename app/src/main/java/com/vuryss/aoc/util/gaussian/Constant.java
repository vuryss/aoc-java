package com.vuryss.aoc.util.gaussian;

import java.math.BigDecimal;

public sealed interface Constant {
    Constant subtract(Constant constant);
    Constant multiply(BigDecimal value);
    Constant divide(BigDecimal value);

    record Point(BigDecimal x, BigDecimal y) implements Constant {
        public Point(long x, long y) {
            this(BigDecimal.valueOf(x), BigDecimal.valueOf(y));
        }

        @Override
        public Point multiply(BigDecimal value) {
            return new Point(x.multiply(value), y.multiply(value));
        }

        @Override
        public Point divide(BigDecimal value) {
            return new Point(x.divide(value, GaussianElimination.MC), y.divide(value, GaussianElimination.MC));
        }

        @Override
        public Point subtract(Constant constant) {
            if (constant instanceof Point(BigDecimal x1, BigDecimal y1)) {
                return new Point(x.subtract(x1), y.subtract(y1));
            }

            throw new RuntimeException("Unsupported constant: " + constant.getClass());
        }
    }
}
