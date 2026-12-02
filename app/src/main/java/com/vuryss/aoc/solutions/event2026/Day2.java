package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import io.vavr.collection.List;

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

    // By sorting the program by characters based on their initial distance from 'r' in the pattern, we get the longest
    // path directly.
    // Starting from red, it visits r, v, b, g, y, o: the colors sorted by distance from red, farthest first.
    private static List<Character> reorder(List<Character> program) {
        return program.sortBy(c -> -distance('r', c));
    }

    private static List<Character> inputToList(String input) {
        return List.ofAll(input.trim().toCharArray());
    }

    private static int distance(char from, char to) {
        return Math.floorMod(PATTERN.indexOf(to) - PATTERN.indexOf(from) - 1, PATTERN.length()) + 1;
    }
}
