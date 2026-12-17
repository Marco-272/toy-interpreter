package interpreter.model.exp;

import com.sun.jdi.Value;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.*;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExpressionTypeCheckTest {
    private static IDictionary<String,IType> emptyEnv(){
        return new MyDictionary<>();
    }

    @Test
    void valueExpReturnsItsOwnType() throws MyException {
        assertEquals(new IntType(), new ValueExp(new IntValue(10)).typecheck(emptyEnv()));
        assertEquals(new BoolType(),new ValueExp(new BoolValue(true)).typecheck(emptyEnv()));
        assertEquals(new StringType(), new ValueExp(new StringValue("test")).typecheck(emptyEnv()));
    }

    @Test
    void varExpReturnsDeclaredTypeAndRejectsUndeclared()throws MyException{
        var env = emptyEnv();
        env.put("x",new IntType());
        assertEquals(new IntType(),new VarExp("x").typecheck(env));
        assertThrows(TypeCheckException.class, () -> new VarExp("missing").typecheck(env));
    }

    @Test
    void arithExpRequiresIntOperandsAndReturnsInt() throws MyException {
        IExp valid = new ArithExp(ArithOp.ADD,
                new ValueExp(new IntValue(2)),
                new ValueExp(new IntValue(3)));
        assertEquals(new IntType(), valid.typecheck(emptyEnv()));

        IExp badFirst = new ArithExp(ArithOp.ADD,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(3)));
        IExp badSecond = new ArithExp(ArithOp.SUB,
                new ValueExp(new IntValue(2)),
                new ValueExp(new BoolValue(false)));

        assertThrows(TypeCheckException.class, () -> badFirst.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badSecond.typecheck(emptyEnv()));
    }

    @Test
    void logicExpRequiresBoolOperandsAndReturnsBool() throws MyException {
        IExp valid = new LogicExp(LogicOp.AND,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new BoolValue(false)));
        assertEquals(new BoolType(), valid.typecheck(emptyEnv()));

        IExp badFirst = new LogicExp(LogicOp.AND,
                new ValueExp(new IntValue(1)),
                new ValueExp(new BoolValue(true)));
        IExp badSecond = new LogicExp(LogicOp.OR,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(0)));

        assertThrows(TypeCheckException.class, () -> badFirst.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badSecond.typecheck(emptyEnv()));
    }

    @Test
    void relationalExpRequiresIntOperandsAndReturnsBool() throws MyException {
        IExp valid = new RelationalExp(RelOp.LT,
                new ValueExp(new IntValue(1)),
                new ValueExp(new IntValue(2)));
        assertEquals(new BoolType(), valid.typecheck(emptyEnv()));

        IExp badFirst = new RelationalExp(RelOp.GT,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(2)));
        IExp badSecond = new RelationalExp(RelOp.LT,
                new ValueExp(new IntValue(1)),
                new ValueExp(new StringValue("2")));

        assertThrows(TypeCheckException.class, () -> badFirst.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> badSecond.typecheck(emptyEnv()));
    }

    @Test
    void readHeapExpUnwrapsRefTypeAndRejectsNonReference() throws MyException {
        var env = emptyEnv();
        env.put("v", new RefType(new IntType()));
        env.put("a", new RefType(new RefType(new IntType())));
        env.put("x", new IntType());

        assertEquals(new IntType(), new ReadHeapExp(new VarExp("v")).typecheck(env));
        assertEquals(new IntType(), new ReadHeapExp(new ReadHeapExp(new VarExp("a"))).typecheck(env));
        assertThrows(TypeCheckException.class, () -> new ReadHeapExp(new VarExp("x")).typecheck(env));
    }

}
