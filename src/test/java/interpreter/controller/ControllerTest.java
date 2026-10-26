package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.statement.IStatement;
import interpreter.model.statement.NopStatement;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    private static PrgState runProgram(IStatement program) throws MyException {
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), program);
        new Controller(new Repository(state), false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws MyException {
        PrgState state = runProgram(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws MyException {
        PrgState state = runProgram(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState emptyState = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new NopStatement());
        try {
            emptyState.getExeStack().pop();
        } catch (Exception ignored) {}

        Controller ctrl = new Controller(new Repository(emptyState), false);
        assertThrows(StatementException.class, () -> ctrl.oneStep(emptyState));
    }
}