package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import io.vavr.collection.Iterator;
import io.vavr.collection.List;

import java.util.Map;

@SuppressWarnings("unused")
public class Day4 implements SolutionInterface {
    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
            """
                rgbrgbrgbr
                ?rv
                o??v???y
                ??bg?v??
                ??b?????
                ???
                """,
            "16"
    );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
            """
                rro??
                ?g
                ?g???
                ??r?????
                ??g?
                ??
                yy?v?o
                ???v
                b?g??
                ?y??v?or
                ????r?o
                ??
                ?????
                ?r??v?r
                """,
            "16"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return String.valueOf(List.ofAll(input.trim().lines()).map(Day4::shortestInstructions).sum());
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return String.valueOf(shortestInstructions(input.trim().replace("\n", "")));
    }

    private static Integer shortestInstructions(String line) {
        return Iterator
                .rangeClosed(1, line.length())
                .find(size -> isSizeCorrect(line, size))
                .getOrElseThrow(() -> new RuntimeException("Size not found"));
    }

    private static boolean isSizeCorrect(String line, int size) {
        return Iterator.range(0, size)
                .forAll(slot -> Iterator.rangeBy(slot, line.length(), size)
                        .map(line::charAt)
                        .filter(c -> c != '?')
                        .distinct()
                        .size() <= 1);
    }
}
