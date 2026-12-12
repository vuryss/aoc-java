package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.StringUtil;
import com.vuryss.aoc.util.gaussian.Constant;
import com.vuryss.aoc.util.gaussian.Equation;
import com.vuryss.aoc.util.gaussian.GaussianElimination;
import io.vavr.collection.HashMap;
import io.vavr.collection.List;

import java.math.BigDecimal;
import java.util.Map;

@SuppressWarnings("unused")
public class Day7 implements SolutionInterface {
    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
                """
                        A is at 10606,13707
                        B is +17,-161 from A
                        C is -91,+60 from D
                        E is at 10379,13888
                        G is +0,-0 from H
                        SHOVEL is between F and C
                        F is at 9960,13817
                        D is between E and B
                        """,
                "10185,13797"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of();
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return locate(input, "SHOVEL");
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return locate(input, "X");
    }

    private static String locate(String input, String name) {
        var solved = GaussianElimination.solve(parseInstructions(input));
        var point = solved.get(name).map(Equation::constant).get();

        return switch (point) {
            case Constant.Point(var x, var y) -> "%s,%s".formatted(x.stripTrailingZeros(), y.stripTrailingZeros());
        };
    }

    private static List<Equation> parseInstructions(String input) {
        return List.ofAll(input.trim().lines()).map(line -> {
            var parts = line.split("\\s");
            var coords = StringUtil.sints(line);

            return switch (line) {
                // X = constant
                case String _ when line.contains(" is at ") -> new Equation(
                        HashMap.of(parts[0], BigDecimal.ONE),
                        new Constant.Point(coords.getFirst(), coords.getLast())
                );
                // X - Y = constant
                case String _ when line.contains(" from ") -> new Equation(
                        HashMap.of(
                                parts[0], BigDecimal.ONE,
                                parts[parts.length - 1], BigDecimal.ONE.negate()
                        ),
                        new Constant.Point(coords.getFirst(), coords.getLast())
                );
                // Z is between X and Y | X -- Z -- Y | 2Z = X + Y | 2Z - X - Y = constant (0,0)
                default -> new Equation(
                        HashMap.of(
                                parts[0], BigDecimal.TWO,
                                parts[3], BigDecimal.ONE.negate(),
                                parts[5], BigDecimal.ONE.negate()
                        ),
                        new Constant.Point(0, 0)
                );
            };
        });
    }
}
