package com.vuryss.aoc.util.gaussian;

import io.vavr.collection.HashMap;
import io.vavr.collection.List;
import io.vavr.collection.Map;

import java.math.BigDecimal;
import java.math.MathContext;

public class GaussianElimination {
    static final MathContext MC = MathContext.DECIMAL128;

    public static Map<String, Equation> solve(List<Equation> equations) {
        return equations.foldLeft(
                HashMap.empty(),
                (solved, equation) -> {
                    // 1. Cancel any existing solved equation by its pivot
                    var reduced = solved.foldLeft(equation, (eq, known) -> eq.eliminate(known._1, known._2));

                    // 2. Skip if nothing is left
                    if (reduced.coefficients().isEmpty()) return solved;

                    // 3. Pick pivot and calculate it's equation
                    // Try to find a pivot which is 1 or -1 to avoid division and ugly decimals, otherwise pick first
                    var selected = reduced.coefficients()
                            .find(t -> t._2.abs().compareTo(BigDecimal.ONE) == 0)
                            .getOrElse(reduced.coefficients().head());
                    String pivot = selected._1;
                    Equation pivotEquation = reduced.divide(selected._2);

                    // 4. Cancel new pivot from existing solved and add the new pivot to the solved
                    return solved
                            .mapValues(eq -> eq.eliminate(pivot, pivotEquation))
                            .put(pivot, pivotEquation);
                }
        );
    }
}
