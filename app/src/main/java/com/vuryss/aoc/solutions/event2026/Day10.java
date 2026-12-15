package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.Direction;
import com.vuryss.aoc.util.StringUtil;
import com.vuryss.aoc.util.func.InputGrid;
import com.vuryss.aoc.util.func.Point;
import io.vavr.Tuple;
import io.vavr.collection.*;

import java.util.Comparator;

@SuppressWarnings("unused")
public class Day10 implements SolutionInterface {
    @Override
    public java.util.Map<String, String> part1Tests() {
        return java.util.Map.of(
                """
                        ###################
                        #@#...#@....#@....#
                        #.#.#.#.###.#.#####
                        #...#.#.#.#.#.#...#
                        #.#####.#.#.#.#.#.#
                        #....S#...#S#...#S#
                        ###################
                        """,
                "28",
                """
                        #########################
                        #@..#.#@....#@..#.#@....#
                        #.###.#.#####.#.#.#####.#
                        #.....#.#...#.#.#.#.#...#
                        #####.#.#.###.###.#.#.###
                        #....S#....S#....S#....S#
                        #########################
                        """,
                "36",
                """
                        #########################
                        #@..#...#@....#.#@......#
                        #.#.#.#.#.#####.#.#.#####
                        #.#...#.#.#.....#.#.....#
                        #.#######.#.###.#.#####.#
                        #...#...#.#...#.#.#...#.#
                        #.#.#.###.###.#.#.###.#.#
                        #.#....S#.....#S#...#..S#
                        #########################
                        """,
                "48",
                """
                        ###################
                        #@#...#@....#@....#
                        #.#.#.#.###.#.#####
                        #...#.#.#.#.#.#...#
                        #.#####.#.#.#.#.#.#
                        #....S#...#S#...#S#
                        ###################
                        
                        #########################
                        #@..#.#@....#@..#.#@....#
                        #.###.#.#####.#.#.#####.#
                        #.....#.#...#.#.#.#.#...#
                        #####.#.#.###.###.#.#.###
                        #....S#....S#....S#....S#
                        #########################
                        
                        #########################
                        #@..#...#@....#.#@......#
                        #.#.#.#.#.#####.#.#.#####
                        #.#...#.#.#.....#.#.....#
                        #.#######.#.###.#.#####.#
                        #...#...#.#...#.#.#...#.#
                        #.#.#.###.###.#.#.###.#.#
                        #.#....S#.....#S#...#..S#
                        #########################
                        """,
                "48384"
        );
    }

    @Override
    public java.util.Map<String, String> part2Tests() {
        return java.util.Map.of(
                """
                        ###################
                        #@#...#@....#@....#
                        #.#.#.#.###.#.#####
                        #...#.#.#.#.#.#...#
                        #.#####.#.#.#.#.#.#
                        #....S#...#S#...#S#
                        ###################
                        """,
                "21",
                """
                        #########################
                        #@..#.#@....#@..#.#@....#
                        #.###.#.#####.#.#.#####.#
                        #.....#.#...#.#.#.#.#...#
                        #####.#.#.###.###.#.#.###
                        #....S#....S#....S#....S#
                        #########################
                        """,
                "16",
                """
                        #########################
                        #@..#...#@....#.#@......#
                        #.#.#.#.#.#####.#.#.#####
                        #.#...#.#.#.....#.#.....#
                        #.#######.#.###.#.#####.#
                        #...#...#.#...#.#.#...#.#
                        #.#.#.###.###.#.#.###.#.#
                        #.#....S#.....#S#...#..S#
                        #########################
                        """,
                "34",
                """
                        ###################
                        #@#...#@....#@....#
                        #.#.#.#.###.#.#####
                        #...#.#.#.#.#.#...#
                        #.#####.#.#.#.#.#.#
                        #....S#...#S#...#S#
                        ###################
                        
                        #########################
                        #@..#.#@....#@..#.#@....#
                        #.###.#.#####.#.#.#####.#
                        #.....#.#...#.#.#.#.#...#
                        #####.#.#.###.###.#.#.###
                        #....S#....S#....S#....S#
                        #########################
                        
                        #########################
                        #@..#...#@....#.#@......#
                        #.#.#.#.#.#####.#.#.#####
                        #.#...#.#.#.....#.#.....#
                        #.#######.#.###.#.#####.#
                        #...#...#.#...#.#.#...#.#
                        #.#.#.###.###.#.#.###.#.#
                        #.#....S#.....#S#...#..S#
                        #########################
                        """,
                "11424"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return List.of(input.trim().split("\n\n")).map(gridInput -> {
            var grid = StringUtil.toCharGrid(gridInput);
            var robots = InputGrid.extractPointsMatchingChar(gridInput, '@');
            var targets = InputGrid.extractPointsMatchingChar(gridInput, 'S');
            var distanceMap = generateDistanceMap(grid, targets);

            return robots.toList().map(position -> distanceMap.get(position).get()).sum().longValue();
        }).product().toString();
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return List.of(input.trim().split("\n\n")).map(gridInput -> {
            var grid = StringUtil.toCharGrid(gridInput);
            var robots = InputGrid.extractPointsMatchingChar(gridInput, '@');
            var targets = InputGrid.extractPointsMatchingChar(gridInput, 'S');
            var distanceMap = generateDistanceMap(grid, targets);

            return parallelStepsToTarget(grid, robots, targets, distanceMap);
        }).product().toString();
    }

    private static long parallelStepsToTarget(char[][] grid, Set<Point> robots, Set<Point> targets, Map<Point, Integer> distances) {
        // A*, heuristic = max robot distance, valid because each move changes a distance by at most 1
        var start = new State(robots.toList(), 0, maxDistanceLeftForAnySingleRobot(robots.toList(), distances));
        var search = new Search(
                PriorityQueue.of(Comparator.<State>comparingInt(s -> s.stepsMade + s.maxDistanceLeft).thenComparingInt(State::maxDistanceLeft), start),
                HashSet.empty()
        );

        return Iterator
                .iterate(search, s -> s.next(grid, distances))
                .find(s -> s.queue.head().maxDistanceLeft() == 0)
                .map(s -> s.queue.head().stepsMade())
                .get();
    }

    private static Map<Point, Integer> generateDistanceMap(char[][] grid, Set<Point> targets) {
        var start = Tuple.of(targets.toMap(p -> Tuple.of(p, 0)), targets, 1);

        return Iterator
                .iterate(start, state -> {
                    var distanceMap = state._1;
                    var points = state._2;
                    var distance = state._3;
                    var nextPoints = points.flatMap(Point::adjacent)
                            .filter(p -> grid[(int) p.y()][(int) p.x()] != '#')
                            .reject(distanceMap::containsKey);

                    return Tuple.of(
                            distanceMap.merge(nextPoints.toMap(p -> Tuple.of(p, distance))),
                            nextPoints,
                            distance + 1
                    );
                })
                .dropUntil(t -> t._2.isEmpty())
                .map(t -> t._1)
                .get();
    }

    private static int maxDistanceLeftForAnySingleRobot(List<Point> robots, Map<Point, Integer> distances) {
        return robots.map(p -> distances.get(p).get()).max().get();
    }

    private record Search(PriorityQueue<State> queue, Set<List<Point>> visited) {
        Search next(char[][] grid, Map<Point, Integer> distances) {
            var dequeue = queue.dequeue();
            var state = dequeue._1;
            var restOfTheQueue = dequeue._2;

            if (visited.contains(state.robots)) return new Search(restOfTheQueue, visited);
            var newVisited = visited.add(state.robots);

            var nextStates = List.of(Direction.values())
                    .map(direction -> state.robots.map(point -> {
                        var tryPoint = point.move(direction);

                        if (grid[(int) tryPoint.y()][(int) tryPoint.x()] == '#')
                            return point; // if we hit wall we do not move

                        return tryPoint;
                    }))
                    .filter(nextPositions -> !newVisited.contains(nextPositions))
                    .map(nextPositions -> new State(nextPositions, state.stepsMade + 1, maxDistanceLeftForAnySingleRobot(nextPositions, distances)));

            return new Search(restOfTheQueue.enqueueAll(nextStates), newVisited);
        }
    }

    private record State(List<Point> robots, int stepsMade, int maxDistanceLeft) {
    }
}
