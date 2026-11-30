package com.vuryss.aoc.solutions.event2024;

import com.vuryss.aoc.solutions.SolutionInterface;
import io.vavr.collection.List;

import java.util.Map;

@SuppressWarnings("unused")
public class Day2 implements SolutionInterface {
    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
                """
                7 6 4 2 1
                1 2 7 8 9
                9 7 6 2 1
                1 3 2 4 5
                8 6 4 4 1
                1 3 6 7 9
                """,
                "2"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
                """
                7 6 4 2 1
                1 2 7 8 9
                9 7 6 2 1
                1 3 2 4 5
                8 6 4 4 1
                1 3 6 7 9
                """,
                "4"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return String.valueOf(parseReports(input).count(Day2::isSafe));
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return String.valueOf(
                parseReports(input)
                        .count(levels -> isSafe(levels)
                                || levels.combinations(levels.length() - 1).exists(Day2::isSafe)));
    }

    private static List<List<Integer>> parseReports(String input) {
        return List.ofAll(input.trim().lines()).map(line -> List.of(line.split("\\s+")).map(Integer::valueOf));
    }

    private static boolean isSafe(List<Integer> levels) {
        var diffs = levels.zipWith(levels.tail(), (a, b) -> b - a);

        return diffs.forAll(d -> d >= 1 && d <= 3) || diffs.forAll(d -> d >= -3 && d <= -1);
    }
}
