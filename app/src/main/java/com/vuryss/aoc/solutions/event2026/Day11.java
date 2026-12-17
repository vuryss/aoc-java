package com.vuryss.aoc.solutions.event2026;

import com.vuryss.aoc.solutions.SolutionInterface;
import com.vuryss.aoc.util.func.BigRange;
import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.List;
import io.vavr.control.Option;

import java.math.BigInteger;


@SuppressWarnings("unused")
public class Day11 implements SolutionInterface {
    @Override
    public java.util.Map<String, String> part1Tests() {
        return java.util.Map.of(
                """
                        acc = acc + 48 if acc < 460
                        acc = 1538 - acc
                        acc = 2109 - acc if acc > 1055
                        acc = acc + 513
                        acc = acc + -8 if acc > 1554
                        acc = 3937 - acc
                        acc = 4773 - acc if acc > 2385
                        acc = acc + 1 if acc > 2380
                        acc = 4765 - acc if acc < 2382
                        acc = acc + -1 if acc < 2384
                        acc = 4769 - acc if acc < 2385
                        acc = acc + -359
                        """,
                "3545");
    }

    @Override
    public java.util.Map<String, String> part2Tests() {
        return java.util.Map.of(
                """
                        acc = acc + 48 if acc < 460
                        acc = 1538 - acc
                        acc = 2109 - acc if acc > 1055
                        acc = acc + 513
                        acc = acc + -8 if acc > 1554
                        acc = 3937 - acc
                        acc = 4773 - acc if acc > 2385
                        acc = acc + 1 if acc > 2380
                        acc = 4765 - acc if acc < 2382
                        acc = acc + -1 if acc < 2384
                        acc = 4769 - acc if acc < 2385
                        acc = acc + -359
                        """,
                "40");
    }

    @Override
    public String part1Solution(String input, boolean isTest) {
        return List.ofAll(input.trim().lines())
                .map(Instruction::parse)
                .foldLeft(2026L, (acc, instruction) -> instruction.matches(acc) ? instruction.apply(acc) : acc)
                .toString();
    }

    @Override
    public String part2Solution(String input, boolean isTest) {
        var everyStartValue = List.of(new ReachableRange(BigRange.of(Long.MIN_VALUE, Long.MAX_VALUE), 1));
        var instructions = List.ofAll(input.trim().lines()).map(Instruction::parse);

        return instructions
                .foldLeft(everyStartValue, (rangeList, instruction) -> {
                    var unchanged = rangeList
                            .flatMap(reachable -> instruction.notMatching(reachable.range).map(reachable::withRange));
                    var changed = rangeList
                            .flatMap(reachable -> instruction.matching(reachable.range).map(reachable::withRange))
                            .map(reachable -> reachable.withRange(instruction.apply(reachable.range)));

                    return mergeOverlappingAddCounts(unchanged.appendAll(changed));
                })
                .filter(r -> r.range.contains(2026))
                .map(r -> r.count)
                .sum()
                .toString();
    }

    private static List<ReachableRange> mergeOverlappingAddCounts(List<ReachableRange> reachables) {
        var numberLine = reachables.map(reach -> Tuple.of(reach.range.minimum(), reach.count))
                .appendAll(
                        reachables.map(reach -> Tuple.of(reach.range.maximum().add(BigInteger.ONE), -reach.count))
                )
                .groupBy(Tuple2::_1)
                .mapValues(v -> v.map(Tuple2::_2).sum().longValue())
                .toList()
                .sortBy(r -> r._1);

        return numberLine
                .sliding(2)
                .<List<ReachableRange>>foldLeft(List.empty(), (list, slide) -> list.append(
                        new ReachableRange(
                                BigRange.of(slide.head()._1, slide.last()._1.subtract(BigInteger.ONE)),
                                (list.isEmpty() ? 0 : list.last().count) + slide.head()._2
                        )
                ))
                .filter(r -> r.count > 0);
    }

    record ReachableRange(BigRange range, long count) {
        ReachableRange withRange(BigRange range) {
            return new ReachableRange(range, count);
        }
    }

    private enum Comparison {ALWAYS, LESS_THAN, GREATER_THAN}

    record Instruction(boolean isAddition, long number, Comparison comparison, long threshold) {
        static Instruction parse(String line) {
            line = line.substring(6);
            var parts = line.split("\\s");
            var isAddition = parts[0].equals("acc");
            var number = Long.parseLong(isAddition ? parts[2] : parts[0]);

            if (parts.length > 3) return new Instruction(
                    isAddition,
                    number,
                    parts[5].equals(">") ? Comparison.GREATER_THAN : Comparison.LESS_THAN,
                    Long.parseLong(parts[6])
            );

            return new Instruction(isAddition, number, Comparison.ALWAYS, 0);
        }

        boolean matches(long acc) {
            return switch (comparison) {
                case ALWAYS -> true;
                case LESS_THAN -> acc < threshold;
                case GREATER_THAN -> acc > threshold;
            };
        }

        Option<BigRange> matching(BigRange range) {
            return switch (comparison) {
                case ALWAYS -> Option.some(range);
                case LESS_THAN -> range.below(threshold);
                case GREATER_THAN -> range.above(threshold);
            };
        }

        Option<BigRange> notMatching(BigRange range) {
            return switch (comparison) {
                case ALWAYS -> Option.none();
                case LESS_THAN -> range.atLeast(threshold);
                case GREATER_THAN -> range.atMost(threshold);
            };
        }

        long apply(long acc) {
            return isAddition ? acc + number : number - acc;
        }

        BigRange apply(BigRange range) {
            var bignum = BigInteger.valueOf(number);
            return isAddition
                    ? range.shiftBy(bignum)
                    : BigRange.of(bignum.subtract(range.maximum()), bignum.subtract(range.minimum()));
        }
    }
}
