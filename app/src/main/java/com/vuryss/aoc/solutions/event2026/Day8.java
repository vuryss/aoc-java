package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.StringUtil;
import io.vavr.collection.Iterator;

import java.util.Map;

@SuppressWarnings("unused")
public class Day8 implements SolutionInterface {
    private static final long START_OFFSET = 100_000_000_000_000L;

    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
                """
                        Seed: abcde
                        Password start: 60
                        Password length: 8
                        """,
                "dceacbed"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
                """
                        Seed: abcde
                        Password start: 60
                        Password length: 8
                        """,
                "edebcaac"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return solve(input, 0);
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return solve(input, START_OFFSET);
    }

    private static String solve(String input, long startOffset) {
        var ints = StringUtil.ints(input);
        var start = ints.getFirst();
        var length = ints.getLast();
        var seed = input.trim().split("\n")[0].trim().split("\\s")[1];
        var lookupPosition = startOffset + start;

        return Iterator.range(lookupPosition, lookupPosition + length)
                .map(position -> reverseLookupLetterFromInitialSeed(seed, position))
                .mkString();
    }

    private static char reverseLookupLetterFromInitialSeed(String seed, long position) {
        return Iterator
                .iterate(position, currentPosition -> {
                    var addedAtStep = addedAtStep(seed, currentPosition);
                    var previousLength = lengthAfterStep(seed, addedAtStep - 1);
                    var offsetInStep = currentPosition - previousLength;

                    // step n copies positions n…2n−1 in reverse
                    return 2 * addedAtStep - offsetInStep;
                })
                .find(p -> p <= seed.length())
                .map(p -> seed.charAt(p.intValue() - 1))
                .get();
    }

    private static long lengthAfterStep(String seed, long step) {
        return seed.length() + (step * (step + 1) / 2);
    }

    private static long addedAtStep(String seed, long position) {
        return Iterator.iterate((long) Math.sqrt(2 * (position - seed.length())), s -> s + 1)
                .find(s -> lengthAfterStep(seed, s) >= position)
                .get();
    }
}
