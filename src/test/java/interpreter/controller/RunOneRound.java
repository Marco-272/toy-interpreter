package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.adt.IStack;
import interpreter.model.adt.MyStack;
import interpreter.model.statement.IStatement;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RunOneRoundTest {
    private Controller controllerFor(IStatement program) throws Exception {
        return new Controller(
                new Repository(PrgState.of(program), "build/test-log.txt"),
                false
        );
    }

    @Test
    void forkCreatesASecondProgramStateInTheSameRound() throws Exception {
        Controller controller = controllerFor(Examples.EX11);
        int maxStates = 0;
        while (controller.runOneRound()) {
            maxStates = Math.max(maxStates, controller.getPrgList().size());
        }
        assertEquals(2, maxStates);
        assertTrue(controller.isFinished());
    }

    @Test
    void roundByRoundGivesTheSameOutputAsAllStep() throws Exception {
        Controller controller = controllerFor(Examples.EX11);
        while (controller.runOneRound()) { }
        List<String> output = controller.getPrgList().getFirst().getOut().toList()
                .stream().map(Object::toString).toList();
        assertEquals(List.of("10", "30", "32", "30"), output);
    }

    @Test
    void aFinishedProgramIsNotExecutedAgain() throws Exception {
        Controller controller = controllerFor(Examples.EX1);
        while (controller.runOneRound()) { }
        assertFalse(controller.runOneRound());
    }

    @Test
    void stackToListReturnsTopFirst() {
        IStack<Integer> stack = new MyStack<>();
        stack.push(1);
        stack.push(2);
        assertEquals(List.of(2, 1), stack.toList());
    }
}