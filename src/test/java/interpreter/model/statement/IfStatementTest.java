package interpreter.model.statement;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IfStatementTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new NopStatement());
    }

    @Test
    void nonBooleanConditionThrows() {
        IStatement ifStmt = new IfStatement(new ValueExp(new IntValue(1)), new NopStatement(), new NopStatement());
        assertThrows(StatementException.class, () -> ifStmt.execute(state));
    }

    @Test
    void pushesCorrectBranchOnStack() throws Exception {
        IStatement thenS = new NopStatement();
        IStatement elseS = new PrintStatement(new ValueExp(new IntValue(1)));

        IStatement ifStmt = new IfStatement(new ValueExp(new BoolValue(true)), thenS, elseS);
        ifStmt.execute(state);

        assertEquals(thenS, state.getExeStack().pop());
    }
}