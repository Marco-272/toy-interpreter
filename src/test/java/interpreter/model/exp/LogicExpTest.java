package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogicExpTest {
    private IDictionary<String, IValue> symTable;

    @BeforeEach
    void setUp(){
        symTable = new MyDictionary<>();
    }

    @Test
    void logicOperatorWorksCorrectly()throws MyException{
        IExp andExp = new LogicExp(LogicOp.AND,new ValueExp(new BoolValue(true)),new ValueExp(new BoolValue(false)));
        assertEquals(new BoolValue(false),andExp.eval(symTable,new MyHeap()));

        IExp orExp = new LogicExp(LogicOp.OR, new ValueExp(new BoolValue(true)),new ValueExp(new BoolValue(false)));
        assertEquals(new BoolValue(true),orExp.eval(symTable,new MyHeap()));
    }

    @Test
    void nonBooleanOperandThrows(){
        IExp invalidExp = new LogicExp(LogicOp.AND, new ValueExp(new BoolValue(true)),new ValueExp(new IntValue(1)));
        assertThrows(ExpressionException.class,()-> invalidExp.eval(symTable,new MyHeap()));
    }
}