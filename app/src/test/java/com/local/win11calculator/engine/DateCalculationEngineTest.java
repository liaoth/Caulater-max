package com.local.win11calculator.engine;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class DateCalculationEngineTest {
    private final DateCalculationEngine engine = new DateCalculationEngine();

    @Test
    public void calculatesDateDifference() {
        assertEquals(
            "相差 10 天（1 周 3 天）",
            engine.calculateDifference(LocalDate.parse("2026-05-01"), LocalDate.parse("2026-05-11"))
        );
    }

    @Test
    public void calculatesDateOffset() {
        assertEquals(
            "7 天后：2026-05-08",
            engine.calculateOffset(LocalDate.parse("2026-05-01"), "7")
        );
    }
}
