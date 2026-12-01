package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.StringUtil;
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
                57
                57
                55
                57
                76
                78
                57
                45
                43
                78
                43
                76
                43
                78
                57
                45
                57
                76
                43
                43
                76
                """,
                "186276"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
                """
                57
                57
                55
                57
                76
                78
                57
                45
                43
                78
                43
                76
                43
                78
                57
                45
                57
                76
                43
                43
                76
                """,
                "193050"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return parseByFrequency(input).takeRight(3).product().toString();
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return parseByFrequency(input).take(3).product().toString();
    }

    private static List<Integer> parseByFrequency(String input) {
        return List.ofAll(StringUtil.ints(input))
                .groupBy(Function.identity())
                .mapValues(List::size)
                .toList()
                .sortBy(Tuple2::_2)
                .map(Tuple2::_1);
    }
}
