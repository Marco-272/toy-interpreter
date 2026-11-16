package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadHeapExpTest {

    @Test
    void readHeapReturnsValueAtAddress() throws MyException {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IHeap heap = new MyHeap();
        int addr = heap.allocate(new IntValue(42));
        symTable.put("v", new RefValue(addr, new IntType()));

        IExp expr = new ReadHeapExp(new VarExp("v"));
        assertEquals(new IntValue(42), expr.eval(symTable, heap));
    }

    @Test
    void readHeapOnNonReferenceExpressionThrows() {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IHeap heap = new MyHeap();
        IExp expr = new ReadHeapExp(new ValueExp(new IntValue(10)));

        assertThrows(ExpressionException.class, () -> expr.eval(symTable, heap));
    }

    @Test
    void readHeapOnMissingAddressThrows() {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        IHeap heap = new MyHeap();
        IExp expr = new ReadHeapExp(new ValueExp(new RefValue(0, new IntType())));

        assertThrows(ExpressionException.class, () -> expr.eval(symTable, heap));
    }
}