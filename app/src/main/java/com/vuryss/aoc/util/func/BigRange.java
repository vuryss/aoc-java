package com.vuryss.aoc.util.func;

import io.vavr.control.Option;

import java.math.BigInteger;

import static java.math.BigInteger.ONE;

public record BigRange(BigInteger minimum, BigInteger maximum) {
    public BigRange {
        if (minimum.compareTo(maximum) > 0) {
            throw new IllegalArgumentException(
                    "Minimum (%d) must be <= maximum (%d)".formatted(minimum, maximum)
            );
        }
    }

    public static BigRange of(BigInteger minimum, BigInteger maximum) {
        return new BigRange(minimum, maximum);
    }

    public static BigRange of(long minimum, long maximum) {
        return BigRange.of(BigInteger.valueOf(minimum), BigInteger.valueOf(maximum));
    }

    public BigRange shiftBy(BigInteger offset) {
        return BigRange.of(minimum.add(offset), maximum.add(offset));
    }

    public BigRange shiftBy(long offset) {
        return shiftBy(BigInteger.valueOf(offset));
    }

    public boolean contains(BigInteger value) {
        return value.compareTo(minimum) >= 0 && value.compareTo(maximum) <= 0;
    }

    public boolean contains(long value) {
        return contains(BigInteger.valueOf(value));
    }

    public Option<BigRange> above(BigInteger threshold) {
        return atLeast(threshold.add(ONE));
    }

    public Option<BigRange> above(long threshold) {
        return above(BigInteger.valueOf(threshold));
    }

    public Option<BigRange> below(BigInteger threshold) {
        return atMost(threshold.subtract(ONE));
    }

    public Option<BigRange> below(long threshold) {
        return below(BigInteger.valueOf(threshold));
    }

    public Option<BigRange> atLeast(BigInteger threshold) {
        if (threshold.compareTo(maximum) > 0) return Option.none();
        if (threshold.compareTo(minimum) <= 0) return Option.some(this);
        return Option.some(BigRange.of(threshold, maximum));
    }

    public Option<BigRange> atLeast(long threshold) {
        return atLeast(BigInteger.valueOf(threshold));
    }

    public Option<BigRange> atMost(BigInteger threshold) {
        if (threshold.compareTo(minimum) < 0) return Option.none();
        if (threshold.compareTo(maximum) >= 0) return Option.some(this);
        return Option.some(BigRange.of(minimum, threshold));
    }

    public Option<BigRange> atMost(long threshold) {
        return atMost(BigInteger.valueOf(threshold));
    }
}