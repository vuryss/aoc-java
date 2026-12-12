package com.vuryss.aoc.util.gaussian;

import io.vavr.collection.Map;

import java.math.BigDecimal;

public record Equation(Map<String, BigDecimal> coefficients, Constant constant) {
    Equation subtract(Equation other) {
        return new Equation(
                coefficients
                        .merge(other.coefficients.mapValues(BigDecimal::negate), BigDecimal::add)
                        .rejectValues(v -> v.signum() == 0),
                constant.subtract(other.constant)
        );
    }

    Equation multiply(BigDecimal value) {
        return new Equation(
                coefficients.mapValues(v -> v.multiply(value)),
                constant.multiply(value)
        );
    }

    Equation divide(BigDecimal value) {
        return new Equation(
                coefficients.mapValues(v -> v.divide(value, GaussianElimination.MC)),
                constant.divide(value)
        );
    }

    Equation eliminate(String pivot, Equation pivotEquation) {
        return coefficients.get(pivot)
                .map(multiplier -> subtract(pivotEquation.multiply(multiplier)))
                .getOrElse(this);
    }
}
