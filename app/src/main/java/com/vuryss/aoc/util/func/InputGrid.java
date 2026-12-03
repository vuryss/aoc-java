package com.vuryss.aoc.util.func;

import io.vavr.collection.Iterator;
import io.vavr.collection.Set;

public class InputGrid {
    public static Set<Point> extractPointsMatchingChar(String input, char ch) {
        return Iterator.of(input.split("\n"))
                .zipWithIndex()
                .flatMap(row -> Iterator
                        .iterate(row._1.indexOf(ch), x -> row._1.indexOf(ch, x + 1))
                        .takeWhile(x -> x >= 0)
                        .map(x -> new Point(x, row._2)))
                .toSet();
    }
}