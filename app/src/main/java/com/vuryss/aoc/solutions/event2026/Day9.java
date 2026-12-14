package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.Direction;
import com.vuryss.aoc.util.func.Point;
import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.*;

import java.util.function.Function;

@SuppressWarnings("unused")
public class Day9 implements SolutionInterface {
    @Override
    public java.util.Map<String, String> part1Tests() {
        return java.util.Map.of(
                """
                        ...#..
                        ......
                        F...F.
                        L..7..
                        ......
                        ...#..
                        """,
                "290521",
                """
                        F-7
                        |#|
                        L-J
                        """,
                "50104",
                """
                        ..........
                        .|.F..|...
                        ..|....-..
                        ...L.F-..J
                        L...#...-.
                        .....-...|
                        ..7#L..|..
                        |.........
                        ..||..-.-.
                        ..........
                        """,
                "1853455"
        );
    }

    @Override
    public java.util.Map<String, String> part2Tests() {
        return java.util.Map.of(
                """
                        ...#..
                        ......
                        F...F.
                        L..7..
                        ......
                        ...#..
                        """,
                "662985",
                """
                        ..........
                        .|.F..|...
                        ..|....-..
                        ...L.F-..J
                        L...#...-.
                        .....-...|
                        ..7#L..|..
                        |.........
                        ..||..-.-.
                        ..........
                        """,
                "2663193"
        );
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return solve(input, Day9::repairFromNeighbours);
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        return solve(input, Day9::repairFromNeighboursThenChains);
    }

    private static String solve(String input, Function<Map<Point, Tile>, Map<Point, Tile>> repairRound) {
        var tiles = parseTiles(input).toMap(t -> Tuple.of(t.point(), t));

        return Iterator
                .iterate(tiles, repairRound)
                .sliding(2)
                .find(s -> s.head().equals(s.last()))
                .get()
                .head()
                .map(t -> t._2.timeToPrint())
                .sum()
                .toString();
    }

    private static Map<Point, Tile> repairFromNeighboursThenChains(Map<Point, Tile> tiles) {
        var nextTiles = repairFromNeighbours(tiles);

        if (!nextTiles.equals(tiles)) return nextTiles;

        return tiles.mapValues(tile -> {
            if (!tile.isDamaged()) return tile;

            var forcedConnections = forcedConnections(tiles, tile);

            if (forcedConnections.size() != 1) return tile;
            var connectedDirection = forcedConnections.head();
            var chainStart = tiles.get(tile.point().move(connectedDirection)).get();

            // Find other end of the chain
            var chainEnd = Iterator
                    .iterate(Tuple.of(tile, chainStart), tuple -> {
                        var prev = tuple._1;
                        var curr = tuple._2;

                        var next = curr.kind.connectedTo
                                .map(direction -> tiles.get(curr.point().move(direction)).get())
                                .filter(t -> !t.point().equals(prev.point()))
                                .head();

                        return Tuple.of(curr, next);
                    })
                    .find(t -> t._2.isDamaged())
                    .map(Tuple2::_2)
                    .get();

            // Idea: check if the chain ends in a point next to the chain start, if so - do NOT connect those,
            // this leaves the possible connection with 1 less and is able to resolve the puzzle
            return HashSet.of(Direction.values())
                    .find(direction -> tile.point().move(direction).equals(chainEnd.point()))
                    .map(siblingDirection -> HashSet.of(Direction.values())
                            .filter(direction -> direction != siblingDirection && direction != connectedDirection)
                            .filter(direction -> tiles.get(tile.point().move(direction)).exists(t -> t.kind.possiblyConnectTo.contains(direction.opposite()))))
                    .filter(availableDirections -> availableDirections.size() == 1)
                    .map(availableDirections -> HashSet.of(connectedDirection, availableDirections.head()))
                    .map(connections -> new Tile(tile.point(), Kind.withConnections(connections)))
                    .getOrElse(tile);
        });
    }

    private static Map<Point, Tile> repairFromNeighbours(Map<Point, Tile> tiles) {
        return tiles.mapValues(tile -> {
            if (!tile.isDamaged()) return tile;

            var forcedConnections = forcedConnections(tiles, tile);

            if (forcedConnections.size() == 2) {
                return new Tile(tile.point(), Kind.withConnections(forcedConnections));
            }

            var possibleConnection = possibleDirections(tiles, tile);

            if (possibleConnection.size() == 2) {
                return new Tile(tile.point(), Kind.withConnections(possibleConnection));
            }

            return tile;
        });
    }

    private static Set<Direction> forcedConnections(Map<Point, Tile> tiles, Tile tile) {
        return HashSet.of(Direction.values())
                .filter(direction -> tiles.get(tile.point().move(direction))
                        .exists(t -> t.kind.connectedTo.contains(direction.opposite())));
    }

    private static Set<Direction> possibleDirections(Map<Point, Tile> tiles, Tile tile) {
        return HashSet.of(Direction.values())
                .filter(direction -> tiles.get(tile.point().move(direction))
                        .exists(t -> t.kind.possiblyConnectTo.contains(direction.opposite())));
    }

    private static List<Tile> parseTiles(String input) {
        return List.ofAll(input.trim().lines()).zipWithIndex().flatMap(tuple -> {
            var line = tuple._1;
            var y = tuple._2;

            return List.ofAll(line.toCharArray()).zipWithIndex().map(charWithIndex -> {
                var ch = charWithIndex._1;
                var x = charWithIndex._2;
                var point = new Point(x, y);

                return List.of(Kind.values())
                        .find(k -> k.symbol == ch)
                        .map(k -> new Tile(point, k))
                        .getOrElseThrow(() -> new IllegalArgumentException("Invalid tile: " + ch));
            });
        });
    }

    private enum Kind {
        OBSTRUCTION('#', 0, HashSet.empty(), HashSet.empty()),
        DAMAGED('.', 0, HashSet.empty(), HashSet.of(Direction.values())),
        VERTICAL('|', 2, HashSet.of(Direction.U, Direction.D), HashSet.of(Direction.U, Direction.D)),
        HORIZONTAL('-', 3, HashSet.of(Direction.L, Direction.R), HashSet.of(Direction.L, Direction.R)),
        DOWN_RIGHT('F', 5, HashSet.of(Direction.D, Direction.R), HashSet.of(Direction.D, Direction.R)),
        DOWN_LEFT('7', 7, HashSet.of(Direction.D, Direction.L), HashSet.of(Direction.D, Direction.L)),
        UP_RIGHT('L', 11, HashSet.of(Direction.U, Direction.R), HashSet.of(Direction.U, Direction.R)),
        UP_LEFT('J', 13, HashSet.of(Direction.U, Direction.L), HashSet.of(Direction.U, Direction.L));

        final char symbol;
        final long baseTime;
        final Set<Direction> connectedTo;
        final Set<Direction> possiblyConnectTo;

        Kind(char symbol, long baseTime, Set<Direction> connectedTo, Set<Direction> possiblyConnectTo) {
            this.symbol = symbol;
            this.baseTime = baseTime;
            this.connectedTo = connectedTo;
            this.possiblyConnectTo = possiblyConnectTo;
        }

        static Kind withConnections(Set<Direction> directions) {
            return List.of(values()).find(k -> k.connectedTo.equals(directions)).get();
        }
    }

    private record Tile(Point point, Kind kind) {
        long timeToPrint() {
            return kind.baseTime * (1 + point.y() + 1000 * point.x());
        }

        boolean isDamaged() {
            return kind == Kind.DAMAGED;
        }
    }
}
