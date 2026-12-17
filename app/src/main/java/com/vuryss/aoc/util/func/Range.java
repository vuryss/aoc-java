package com.vuryss.aoc.util.func;

import io.vavr.control.Option;

public record Range(long minimum, long maximum) {
    public Range {
        if (minimum > maximum) {
            throw new IllegalArgumentException("Minimum (%d) must be <= maximum (%d)".formatted(minimum, maximum));
        }
    }

    public static Range of(long minimum, long maximum) {
        return new Range(minimum, maximum);
    }

    public Range shiftBy(long offset) {
        return Range.of(Math.addExact(minimum, offset), Math.addExact(maximum, offset));
    }

    public boolean contains(long value) {
        return value >= minimum && value <= maximum;
    }

    public Option<Range> above(long threshold) {
        if (threshold >= maximum) return Option.none();
        if (threshold < minimum) return Option.some(this);
        return Option.some(Range.of(threshold + 1, maximum));
    }

    public Option<Range> below(long threshold) {
        if (threshold <= minimum) return Option.none();
        if (threshold > maximum) return Option.some(this);
        return Option.some(Range.of(minimum, threshold - 1));
    }

    public Option<Range> atLeast(long threshold) {
        if (threshold > maximum) return Option.none();
        if (threshold <= minimum) return Option.some(this);
        return Option.some(Range.of(threshold, maximum));
    }

    public Option<Range> atMost(long threshold) {
        if (threshold < minimum) return Option.none();
        if (threshold >= maximum) return Option.some(this);
        return Option.some(Range.of(minimum, threshold));
    }
}
