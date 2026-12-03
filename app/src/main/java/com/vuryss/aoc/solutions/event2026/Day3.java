package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.func.InputGrid;
import com.vuryss.aoc.util.func.Point;

import java.util.Map;
import java.util.function.BiPredicate;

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
        return String.valueOf(countSquares(input, (corner1, corner2) -> corner1.y() == corner2.y()));
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return String.valueOf(countSquares(input, (corner1, corner2) -> corner1.y() <= corner2.y()));
    }

    private static long countSquares(String input, BiPredicate<Point, Point> verticalComparison) {
        var trees = InputGrid.extractPointsMatchingChar(input, '#');

        return trees.iterator()
                .flatMap(corner1 -> trees.iterator()
                        .filter(corner2 -> verticalComparison.test(corner1, corner2) && corner2.x() > corner1.x())
                        .filter(corner2 -> {
                                var rotatedSide = corner2.minus(corner1).rotate();
                                var corner3 = corner1.plus(rotatedSide);
                                var corner4 = corner2.plus(rotatedSide);
                                return trees.contains(corner3) && trees.contains(corner4);
                        }))
                .size();
    }
}
