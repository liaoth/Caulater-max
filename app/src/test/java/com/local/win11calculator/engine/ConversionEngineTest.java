package com.local.win11calculator.engine;

import com.local.win11calculator.model.ConverterState;
import com.local.win11calculator.model.UnitCategory;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ConversionEngineTest {
    private final ConversionEngine engine = new ConversionEngine();

    @Test
    public void convertsLength() {
        ConverterState result = engine.calculate(
            new ConverterState(UnitCategory.Length, "1", "米", "厘米", "100", "7.2")
        );
        assertEquals("100", result.getResult());
    }

    @Test
    public void convertsTemperatureWithSpecialFormula() {
        ConverterState result = engine.calculate(
            new ConverterState(UnitCategory.Temperature, "0", "摄氏度", "华氏度", "32", "7.2")
        );
        assertEquals("32", result.getResult());
    }

    @Test
    public void convertsManualCurrencyRate() {
        ConverterState result = engine.calculate(
            new ConverterState(UnitCategory.Currency, "2", "美元", "人民币", "15", "7.5")
        );
        assertEquals("15", result.getResult());
    }
}
