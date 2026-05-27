package com.local.win11calculator.engine;

import com.local.win11calculator.model.BinaryOperator;
import com.local.win11calculator.model.ProgrammerBase;
import com.local.win11calculator.model.ProgrammerState;
import com.local.win11calculator.model.ProgrammerWordSize;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ProgrammerEngineTest {
    private final ProgrammerEngine engine = new ProgrammerEngine();

    @Test
    public void convertsBetweenBases() {
        ProgrammerState state = new ProgrammerState(255, "255", ProgrammerBase.Dec, ProgrammerWordSize.Qword, null, null);
        assertEquals("FF", engine.setBase(state, ProgrammerBase.Hex).getInputText());
        assertEquals("11111111", engine.setBase(state, ProgrammerBase.Bin).getInputText());
    }

    @Test
    public void truncatesToSelectedWordSize() {
        ProgrammerState state = new ProgrammerState(256, "256", ProgrammerBase.Dec, ProgrammerWordSize.Qword, null, null);
        ProgrammerState byteState = engine.setWordSize(state, ProgrammerWordSize.Byte);
        assertEquals(0, byteState.getValue());
        assertEquals("0", byteState.getInputText());
    }

    @Test
    public void evaluatesBitwiseOperations() {
        ProgrammerState left = new ProgrammerState(0b1100, "12", ProgrammerBase.Dec, ProgrammerWordSize.Qword, null, null);
        ProgrammerState pending = engine.beginOperation(left, BinaryOperator.And);
        ProgrammerState right = pending.copy(0b1010, "10", pending.getBase(), pending.getWordSize(), pending.getPendingOperator(), pending.getAccumulator());
        ProgrammerState result = engine.evaluate(right);
        assertEquals(0b1000, result.getValue());
    }

    @Test
    public void shiftsValues() {
        ProgrammerState left = new ProgrammerState(1, "1", ProgrammerBase.Dec, ProgrammerWordSize.Qword, null, null);
        ProgrammerState pending = engine.beginOperation(left, BinaryOperator.Lsh);
        ProgrammerState right = pending.copy(3, "3", pending.getBase(), pending.getWordSize(), pending.getPendingOperator(), pending.getAccumulator());
        assertEquals(8, engine.evaluate(right).getValue());
    }
}
