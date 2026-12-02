package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import io.vavr.Tuple;
import io.vavr.collection.List;
import io.vavr.collection.Map;

import java.util.function.Function;

@SuppressWarnings("unused")
public class Day2 implements SolutionInterface {
    private static final String PATTERN = "roygbv";

    @Override
    public java.util.Map<String, String> part1Tests() {
        return java.util.Map.of(
                "obbvb", "16",
                "roygbv", "11",
                "vbgyor", "30",
                "vvvvvv", "35"
        );
    }

    @Override
    public java.util.Map<String, String> part2Tests() {
        return java.util.Map.of(
                "rybryb", "32",
                "vrvbvg", "33",
                "groovyyoyo", "55",
                "roygbvroygbvroygbv", "103"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return String.valueOf(totalDistance(inputToList(input)));
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return String.valueOf(totalDistance(reorder(inputToList(input))));
    }

    private static long totalDistance(List<Character> program) {
        return program
                .prepend('r')
                .zipWith(program, Day2::distance)
                .sum()
                .longValue();
    }

    private static List<Character> reorder(List<Character> program) {
        return List.unfoldRight(
                Tuple.of('r', counts(program)),
                state -> state.apply(
                        (current, remaining) -> remaining
                                .keySet().maxBy(c -> distance(current, c))
                                .map(next -> Tuple.of(next, Tuple.of(next, decrement(remaining, next))))
                )
        );
    }

    private static Map<Character, Integer> counts(List<Character> program) {
        return program.groupBy(Function.identity()).mapValues(List::size);
    }

    private static Map<Character, Integer> decrement(Map<Character, Integer> counts, char key) {
        return counts.put(key, -1, Integer::sum).filterValues(v -> v > 0);
    }

    private static List<Character> inputToList(String input) {
        return List.ofAll(input.trim().toCharArray());
    }

    private static int distance(char from, char to) {
        return Math.floorMod(PATTERN.indexOf(to) - PATTERN.indexOf(from) - 1, PATTERN.length()) + 1;
    }
}
