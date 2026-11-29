package com.vuryss.aoc.solutions.event2024;

import com.vuryss.aoc.solutions.SolutionInterface;
import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.List;

import java.util.Map;
import java.util.function.Function;

@SuppressWarnings("unused")
public class Day1 implements SolutionInterface {
    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
                """
                3   4
                4   3
                2   5
                1   3
                3   9
                3   3
                """,
                "11"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
                """
                3   4
                4   3
                2   5
                1   3
                3   9
                3   3
                """,
                "31"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return parseColumns(input)
                .map(List::sorted, List::sorted)
                .apply((left, right) -> left.zipWith(right, (a, b) -> Math.abs(a - b)))
                .sum()
                .toString();
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return parseColumns(input)
                .map2(right -> right.groupBy(Function.identity()).mapValues(List::size))
                .apply((left, counts) -> left.map(i -> i * counts.getOrElse(i, 0)))
                .sum()
                .toString();
    }

    private static Tuple2<List<Integer>, List<Integer>> parseColumns(String input) {
        return List.ofAll(input.trim().lines())
                .map(line -> line.split("\\s+", 2))
                .unzip(parts -> Tuple.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
    }
}
