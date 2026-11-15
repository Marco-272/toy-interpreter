package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RelationalExpTest {
    private IDictionary<String, IValue> symTable;

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
    }

    private static IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    @Test
    void testLessThan() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(RelOp.LT, num(3), num(5)).eval(symTable,new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(RelOp.LT, num(5), num(3)).eval(symTable,new MyHeap()));
    }

    @Test
    void testLessOrEqual() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(RelOp.LE, num(5), num(5)).eval(symTable,new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(RelOp.LE, num(6), num(5)).eval(symTable,new MyHeap()));
    }

    @Test
    void testEqual() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(RelOp.EQ, num(4), num(4)).eval(symTable,new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(RelOp.EQ, num(4), num(5)).eval(symTable,new MyHeap()));
    }

    @Test
    void testNotEqual() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(RelOp.NE, num(4), num(5)).eval(symTable,new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(RelOp.NE, num(4), num(4)).eval(symTable,new MyHeap()));
    }

    @Test
    void testGreaterThan() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(RelOp.GT, num(7), num(2)).eval(symTable,new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(RelOp.GT, num(2), num(7)).eval(symTable,new MyHeap()));
    }

    @Test
    void testGreaterOrEqual() throws MyException {
        assertEquals(new BoolValue(true), new RelationalExp(RelOp.GE, num(7), num(7)).eval(symTable,new MyHeap()));
        assertEquals(new BoolValue(false), new RelationalExp(RelOp.GE, num(6), num(7)).eval(symTable,new MyHeap()));
    }

    @Test
    void nonIntegerFirstOperandThrows() {
        IExp exp = new RelationalExp(RelOp.LT, new ValueExp(new BoolValue(true)), num(5));
        assertThrows(ExpressionException.class, () -> exp.eval(symTable,new MyHeap()));
    }

    @Test
    void nonIntegerSecondOperandThrows() {
        IExp exp = new RelationalExp(RelOp.EQ, num(5), new ValueExp(new StringValue("5")));
        assertThrows(ExpressionException.class, () -> exp.eval(symTable,new MyHeap()));
    }
}