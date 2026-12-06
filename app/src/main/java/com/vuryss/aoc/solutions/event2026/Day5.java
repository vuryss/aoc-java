package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import io.vavr.collection.HashSet;
import io.vavr.collection.Iterator;
import io.vavr.collection.List;

import java.util.Map;
import java.util.function.UnaryOperator;

@SuppressWarnings("unused")
public class Day5 implements SolutionInterface {
    private static final int MAX_COOK_TIME = 9999;

    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
            "[9] [*9] [/2] [1->9] [oct] [bksp]",
            "4268"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
            "[9] [*9] [/2] [1->9] [oct] [bksp]",
            "35332647"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return pressButtons(input)
                .drop(3)
                .head()
                .seen
                .sum()
                .toString();
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return pressButtons(input)
                .find(s -> s.fresh.isEmpty())
                .get()
                .seen
                .sum()
                .toString();
    }

    private static Iterator<State> pressButtons(String input) {
        var operations = parseOperations(input);
        var initialDisplay = HashSet.of(0);

        return Iterator.iterate(new State(initialDisplay, initialDisplay), s -> s.next(operations));
    }

    private record State(HashSet<Integer> seen, HashSet<Integer> fresh) {
        State next(List<UnaryOperator<Integer>> operations) {
            return fresh
                    .flatMap(number -> operations.map(o -> o.apply(number)).filter(n -> n <= MAX_COOK_TIME))
                    .removeAll(seen)
                    .transform(newFresh -> new State(seen.union(newFresh), newFresh));
        }
    }

    private static List<UnaryOperator<Integer>> parseOperations(String input) {
        return List.of(input.trim().split("\\s+"))
                .map(s -> s.substring(1, s.length() - 1))
                .map(s -> switch (s) {
                    case "oct" -> time -> Integer.parseInt(Integer.toOctalString(time));
                    case "bksp" -> time -> time / 10;
                    case String _ when s.startsWith("*") -> time -> time * (s.charAt(1) - '0');
                    case String _ when s.startsWith("/") -> time -> time / (s.charAt(1) - '0');
                    case String _ when s.contains("->") -> time ->
                            Integer.parseInt(Integer.toString(time).replace(s.charAt(0), s.charAt(3)));
                    default -> time -> time * 10 + (s.charAt(0) - '0');
                });
    }
}
