package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.*;
import com.vuryss.aoc.util.func.InputGrid;
import com.vuryss.aoc.util.func.Point;
import io.vavr.Tuple;
import io.vavr.collection.*;

import java.util.ArrayDeque;

@SuppressWarnings("unused")
public class Day12 implements SolutionInterface {
    @Override
    public java.util.Map<String, String> part1Tests() {
        return java.util.Map.of(
                """
                        Room "T":
                        
                        92tt9
                        2929t
                        TTt2T
                        ttt29
                        99t9t
                        
                        ##.##
                        ##..#
                        ..#..
                        #...#
                        ##.##
                        
                        
                        Room "t":
                        
                        t9tt9
                        9t2tt
                        t9t9t
                        tt22t
                        9tt29
                        
                        ##.##
                        ##..#
                        ..#..
                        #..##
                        ##.##
                        
                        
                        Room "9":
                        
                        92229
                        ttt9t
                        t2ttt
                        t9t29
                        9tt9t
                        
                        ##.##
                        ###.#
                        ..#..
                        #.###
                        ##.##
                        
                        
                        Room "2":
                        
                        92299
                        222t2
                        222t2
                        9t222
                        29229
                        
                        ##.##
                        #..##
                        ..#..
                        ##..#
                        ##.##
                        """,
                "19472200"
        );
    }

    @Override
    public java.util.Map<String, String> part2Tests() {
        return java.util.Map.of();
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        var rooms = List.of(input.trim().split("\n\n\n")).map(Day12::constructRoom);

        var level0 = rooms.toMap(Room::id, this::mapMundaneRoomPaths);
        var level9 = Iterator
                .iterate(level0, level -> rooms.toMap(Room::id, r -> mapRecursivePaths(r, level)))
                .drop(9)
                .head();

        return String.valueOf(level9.get('T').get().get(Direction.L).get().get(Direction.R).get());
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return "Merry Christmas!";
    }

    private Map<Direction, Map<Direction, Long>> mapRecursivePaths(Room room, Map<Character, Map<Direction, Map<Direction, Long>>> levelBelow) {
        return room.exits
                .map((exitPoint, direction) -> {
                    var found = new java.util.HashMap<Direction, Long>();
                    var queue = new ArrayDeque<State2>();
                    queue.addLast(new State2(exitPoint, direction, 0));

                    while (!queue.isEmpty()) {
                        var state = queue.removeFirst();
                        var py = (int) state.point.y();
                        var px = (int) state.point.x();
                        var innerRoomPaths = levelBelow.get(room.recursive[py][px]).get();
                        var directions = innerRoomPaths.get(state.direction).getOrElse(HashMap.empty());

                        for (var next : directions) {
                            var nextDirection = next._1;
                            var neededSteps = next._2;
                            var nextPoint = state.point.move(nextDirection);
                            var nx = (int) nextPoint.x();
                            var ny = (int) nextPoint.y();

                            if (room.exits.get(state.point).contains(nextDirection)) {
                                found.put(nextDirection, state.steps + neededSteps);
                                continue;
                            }

                            if (!(nx >= 0 && nx < room.recursive.length && ny >= 0 && ny < room.recursive.length))
                                continue;

                            queue.addLast(new State2(nextPoint, nextDirection.opposite(), state.steps + neededSteps + 1));
                        }
                    }

                    return Tuple.of(direction, HashMap.ofAll(found));
                });
    }

    private Map<Direction, Map<Direction, Long>> mapMundaneRoomPaths(Room room) {
        return room.exits
                .map((exitPoint, direction) -> {
                    var directionSteps = Iterator.iterate(new Wave(HashMap.empty(), HashSet.of(exitPoint), 0), wave -> wave.next(room))
                            .find(wave -> wave.frontier.isEmpty())
                            .get()
                            .reached
                            .remove(exitPoint)
                            .filterKeys(p -> room.exits().containsKey(p))
                            .mapKeys(p -> room.exits.get(p).get());

                    return Tuple.of(direction, directionSteps);
                });
    }

    private static Room constructRoom(String roomInput) {
        var parts = roomInput.trim().split("\n\n");
        var id = Regex.matchFirstGroup("\"(\\w)\":", parts[0]).charAt(0);
        var recursive = StringUtil.toCharGrid(parts[1]);
        var mundane = InputGrid.extractPointsMatchingChar(parts[2], '.');
        var middle = recursive.length / 2;
        var middlePoint = new Point(middle, middle);
        var exits = List.of(Direction.values()).toMap(direction -> middlePoint.move(direction, middle), direction -> direction);

        return new Room(id, recursive, mundane, exits);
    }

    private record Wave(Map<Point, Long> reached, Set<Point> frontier, long steps) {
        Wave next(Room room) {
            var newReached = reached.merge(frontier.toMap(p -> p, _ -> steps));
            var newFrontier = frontier.flatMap(Point::adjacent).intersect(room.mundane).removeAll(newReached.keySet());
            return new Wave(newReached, newFrontier, steps + 1);
        }
    }

    private record Room(char id, char[][] recursive, Set<Point> mundane, Map<Point, Direction> exits) {
    }

    private record State(Point point, long steps) {
    }

    private record State2(Point point, Direction direction, long steps) {
    }
}
