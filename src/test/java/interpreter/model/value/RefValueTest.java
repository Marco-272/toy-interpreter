package interpreter.model.value;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.statement.NopStatement;
import interpreter.model.statement.VarDeclStatement;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefValueTest {

    @Test
    void refVariableGetsDefaultValue() throws MyException{
        PrgState state = PrgState.of(new NopStatement());
        new VarDeclStatement("x",new RefType(new IntType())).execute(state);

        assertEquals(new RefValue(0,new IntType()),state.getSymTable().lookup("x"));
    }

    @Test
    void nestedRefTypesCompareRecursively(){
        var refInt = new RefType(new IntType());
        var refRefInt1 = new RefType(new RefType(new IntType()));
        var refRefInt2 = new RefType(new RefType(new IntType()));

        assertEquals(refRefInt1, refRefInt2);
        assertNotEquals(refInt, refRefInt1);
    }
}