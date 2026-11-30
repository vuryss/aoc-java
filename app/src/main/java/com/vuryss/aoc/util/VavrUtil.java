package com.vuryss.aoc.util;

import java.util.function.Function;

public class VavrUtil {
    /**
     * Prints the value with a label and returns it unchanged. Use with {@code transform} to inspect a Vavr chain:
     *
     * <pre>{@code
     * reports.transform(dump("reports"))   // reports: List(List(7, 6, 4, 2, 1), ...)
     *        .filter(Day2::isSafe)
     *        .transform(dump("safe"))
     * }</pre>
     *
     * <p>Prefer this to {@code peek}, which on eager types like {@code List} only sees the first element.
     * Call {@code .toList()} before dumping an {@code Iterator}, otherwise it prints {@code Iterator(?)}.
     */
    public static <C> Function<C, C> dump(String label) {
        return c -> { System.out.println(label + ": " + c); return c; };
    }
}
