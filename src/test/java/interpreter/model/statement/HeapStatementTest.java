package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeapStatementTest {
    private PrgState state;

    @BeforeEach
    void setup() throws MyException {
        state = PrgState.of(new NopStatement());
        new VarDeclStatement("v", new RefType(new IntType())).execute(state);
    }


    @Test
    void newAllocatesAtAddressOneAndUpdatesTheVariable() throws MyException {
        new NewStatement("v", new ValueExp(new IntValue(20))).execute(state);
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newWithUndeclaredVariableThrows() {
        var exp = new ValueExp(new IntValue(20));
        assertThrows(StatementException.class,
                () -> new NewStatement("undeclared", exp).execute(state));
    }

    @Test
    void newWithNonReferenceVariableThrows() throws MyException {
        new VarDeclStatement("x", new IntType()).execute(state);
        var exp = new ValueExp(new IntValue(20));
        assertThrows(StatementException.class,
                () -> new NewStatement("x", exp).execute(state));
    }

    @Test
    void newWithAValueOfTheWrongTypeThrows() {
        var exp = new ValueExp(new BoolValue(true));
        assertThrows(StatementException.class,
                () -> new NewStatement("v", exp).execute(state));
    }

    @Test
    void writeHeapUpdatesExistingLocation() throws MyException {
        new NewStatement("v", new ValueExp(new IntValue(20))).execute(state);
        new WriteHeapStatement("v", new ValueExp(new IntValue(30))).execute(state);

        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void writeHeapWithUndeclaredVariableThrows() {
        var exp = new ValueExp(new IntValue(30));
        assertThrows(StatementException.class,
                () -> new WriteHeapStatement("undeclared", exp).execute(state));
    }

    @Test
    void writeHeapWithNonReferenceVariableThrows() throws MyException {
        new VarDeclStatement("x", new IntType()).execute(state);
        var exp = new ValueExp(new IntValue(30));
        assertThrows(StatementException.class,
                () -> new WriteHeapStatement("x", exp).execute(state));
    }

    @Test
    void writeHeapWithAddressNotInHeapThrows() {
        var exp = new ValueExp(new IntValue(30));
        assertThrows(StatementException.class,
                () -> new WriteHeapStatement("v", exp).execute(state));
    }

    @Test
    void writeHeapWithWrongValueTypeThrows() throws MyException {
        new NewStatement("v", new ValueExp(new IntValue(20))).execute(state);
        var wrongExp = new ValueExp(new BoolValue(false));
        assertThrows(StatementException.class,
                () -> new WriteHeapStatement("v", wrongExp).execute(state));
    }
}