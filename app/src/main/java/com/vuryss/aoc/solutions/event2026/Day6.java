package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.func.Point;
import com.vuryss.aoc.util.func.StringUtil;
import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.*;

@SuppressWarnings("unused")
public class Day6 implements SolutionInterface {
    private final static int TEST_TARGET_LIGHT = 7;
    private final static int TARGET_LIGHT = 2026;
    private final static Map<Integer, Point> TEST_GUIDE_POINTS = HashMap.of(
            1, new Point(11, 20),
            2, new Point(10, 22),
            3, new Point(12, 20)
    );
    private final static Map<Integer, Point> GUIDE_POINTS = HashMap.of(
            1, new Point(47, 30),
            2, new Point(29, 59),
            3, new Point(56, 35)
    );

    @Override
    public java.util.Map<String, String> part1Tests() {
        return java.util.Map.of(
                """
                        7-8
                        6-9,8
                        1-4,6
                        5-7,6,2
                        9-2,4
                        3-1
                        8-3
                        """,
                "6"
        );
    }

    @Override
    public java.util.Map<String, String> part2Tests() {
        return java.util.Map.of(
                """
                        7-8
                        6-9,8
                        1-4,6
                        5-7,6,2
                        9-2,4
                        3-1
                        8-3
                        """,
                "12,22"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        var lights = Lights.parse(input);
        var deepestLight = depths(lights).maxBy(Tuple2::_2).get()._1;

        return String.valueOf(deepestLight);
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        var positions = positions(gridRows(Lights.parse(input)));
        var target = locateBasedOnGuidePoints(
                positions,
                isTest ? TEST_GUIDE_POINTS : GUIDE_POINTS,
                isTest ? TEST_TARGET_LIGHT : TARGET_LIGHT);

        return "%d,%d".formatted(target.x(), target.y());
    }

    private static Point locateBasedOnGuidePoints(
            Map<Integer, Point> positions,
            Map<Integer, Point> guidePoints,
            int targetId) {
        var expected1to2 = guidePoints.get(2).get().minus(guidePoints.get(1).get());
        var expected1to3 = guidePoints.get(3).get().minus(guidePoints.get(1).get());

        var current1to2 = positions.get(2).get().minus(positions.get(1).get());
        var current1to3 = positions.get(3).get().minus(positions.get(1).get());
        var current1toTarget = positions.get(targetId).get().minus(positions.get(1).get());

        var deltas = Tuple.of(current1to2, current1to3, current1toTarget);

        var foundDelta = Stream.iterate(deltas, rotated -> rotated.map(Point::rotate, Point::rotate, Point::rotate))
                .take(4)
                .flatMap(oriented -> List.of(oriented, oriented.map(Point::flipHorizontal, Point::flipHorizontal, Point::flipHorizontal)))
                .find(oriented -> expected1to2.equals(oriented._1) && expected1to3.equals(oriented._2))
                .get();

        return guidePoints.get(1).get().plus(foundDelta._3);
    }

    private static Map<Integer, Point> positions(Stream<Vector<Integer>> rows) {
        return HashMap.ofEntries(rows
                .zipWithIndex((row, y) -> row.zipWithIndex((id, x) -> Tuple.of(id, new Point(x, y))))
                .flatMap(row -> row));
    }

    private static Stream<Vector<Integer>> gridRows(Lights lights) {
        return Stream.iterate(new Rows(Vector.empty(), topRow(lights)), rows -> rows.next(lights))
                .map(Rows::current)
                .takeWhile(Traversable::nonEmpty);
    }

    private static Vector<Integer> topRow(Lights lights) {
        var corners = lights.corners();
        var border = lights.border();
        var topLeftCorner = corners.head();
        var start = Vector.of(topLeftCorner, lights.neighbours(topLeftCorner).head());

        // Walk along the border from one corner until we reach the next one.
        return Stream.iterate(start, row ->
                        row.append(lights.neighbours(row.last()).intersect(border).removeAll(row).head()))
                .find(row -> corners.contains(row.last()))
                .get();
    }

    private static Map<Integer, Integer> depths(Lights lights) {
        return Stream.iterate(new Wave(HashMap.empty(), lights.border(), 1), wave -> wave.next(lights))
                .find(wave -> wave.frontier.isEmpty())
                .get()
                .depths();
    }

    private record Lights(Map<Integer, Set<Integer>> connections) {
        static Lights parse(String input) {
            return new Lights(
                    List.ofAll(input.trim().lines())
                            .map(StringUtil::ints)
                            .flatMap(ids -> ids.tail().map(id -> Tuple.of(ids.head(), id)))
                            .flatMap(link -> List.of(link, link.swap()))
                            .groupBy(Tuple2::_1)
                            .mapValues(links -> links.map(Tuple2::_2).toSet())
            );
        }

        Set<Integer> neighbours(int id) {
            return connections.get(id).get();
        }

        Set<Integer> corners() {
            return connections.filterValues(neighbours -> neighbours.size() == 2).keySet();
        }

        Set<Integer> border() {
            return connections.filterValues(neighbours -> neighbours.size() < 4).keySet();
        }
    }

    private record Wave(Map<Integer, Integer> depths, Set<Integer> frontier, int depth) {
        Wave next(Lights lights) {
            var reached = depths.merge(frontier.toMap(id -> id, _ -> depth));
            var newFrontier = frontier.flatMap(lights::neighbours).removeAll(reached.keySet());

            return new Wave(reached, newFrontier, depth + 1);
        }
    }

    private record Rows(Vector<Integer> above, Vector<Integer> current) {
        Rows next(Lights lights) {
            // Each light has exactly one neighbor that is neither above nor beside it: the one below.
            // The last row has none, so the next row comes out empty and the iteration stops.
            var below = current.flatMap(id -> lights.neighbours(id).removeAll(above).removeAll(current));

            return new Rows(current, below);
        }
    }
}