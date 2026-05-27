package com.local.win11calculator.engine;

import com.local.win11calculator.model.AngleUnit;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class CalculatorEngineTest {
    private final CalculatorEngine engine = new CalculatorEngine();

    @Test
    public void honorsOperatorPrecedence() {
        assertEquals("14", engine.evaluate("2+3*4", AngleUnit.Degree).getDisplay());
        assertEquals("20", engine.evaluate("(2+3)*4", AngleUnit.Degree).getDisplay());
    }

    @Test
    public void formatsDecimalResults() {
        assertEquals("0.3", engine.evaluate("0.1+0.2", AngleUnit.Degree).getDisplay());
    }

    @Test
    public void rejectsDivisionByZero() {
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate("8/0", AngleUnit.Degree));
    }

    @Test
    public void supportsScientificFunctionsAndAngleUnits() {
        assertEquals("0.5", engine.evaluate("sin(30)", AngleUnit.Degree).getDisplay());
        assertEquals("2", engine.evaluate("log(100)", AngleUnit.Degree).getDisplay());
        assertEquals("120", engine.evaluate("5!", AngleUnit.Degree).getDisplay());
    }

    @Test
    public void rejectsInvalidFactorialInput() {
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate("2.5!", AngleUnit.Degree));
    }
}
