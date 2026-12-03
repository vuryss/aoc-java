package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.func.InputGrid;

import java.util.Map;

@SuppressWarnings("unused")
public class Day3 implements SolutionInterface {
    @Override
    public Map<String, String> part1Tests() {
        return Map.of(
            """
            #...#
            .....
            .....
            .....
            #...#
            """,
            "1",
            """
            .#..#
            .....
            .....
            .#..#
            .....
            """,
            "1",
            """
            .....
            .....
            .##..
            .##..
            .....
            """,
            "1",
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """,
            "1",
            """
            #..#
            .##.
            .##.
            #..#
            """,
            "2",
            """
            #...#
            .....
            ..#.#
            .....
            #.#.#
            """,
            "2",
            """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
            """,
            "2",
            """
            .##..
            .##.#
            .....
            #.##.
            ..##.
            """,
            "2",
            """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
            """,
            "5",
            """
            #####
            #####
            #####
            #####
            #####
            """,
            "30"
        );
    }

    @Override
    public Map<String, String> part2Tests() {
        return Map.of(
            """
            #...#
            .....
            .....
            .....
            #...#
            """,
            "1",
            """
            .#...
            ....#
            .....
            #....
            ...#.
            """,
            "1",
            """
            ..#..
            .....
            #...#
            .....
            ..#..
            """,
            "1",
            """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
            """,
            "1",
            """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
            """,
            "6",
            """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
            """,
            "6",
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """,
            "5",
            """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
            """,
            "196"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        var trees = InputGrid.extractPointsMatchingChar(input, '#');

        return trees.iterator()
                .map(corner1 -> trees.iterator()
                        .filter(corner2 -> corner2.y() == corner1.y() && corner2.x() > corner1.x())
                        .map(corner2 -> corner2.minus(corner1))
                        .count(diff -> {
                            var corner3 = corner1.plus(diff.rotate());
                            var corner4 = corner3.plus(diff);
                            return trees.contains(corner3) && trees.contains(corner4);
                        }))
                .sum()
                .toString();
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        var trees = InputGrid.extractPointsMatchingChar(input, '#');

        return trees.iterator()
                .map(corner1 -> trees.iterator()
                        .filter(corner2 -> corner2.y() >= corner1.y() && corner2.x() > corner1.x())
                        .map(corner2 -> corner2.minus(corner1))
                        .count(diff -> {
                            var corner3 = corner1.plus(diff.rotate());
                            var corner4 = corner3.plus(diff);
                            return trees.contains(corner3) && trees.contains(corner4);
                        }))
                .sum()
                .toString();
    }
}
