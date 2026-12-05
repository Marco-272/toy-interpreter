package interpreter.model.statement;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WhileStatementTest {
    @TempDir
    Path dir;

    private PrgState runProgram(IStatement program) throws MyException, InterruptedException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void whileWithNonBooleanConditionThrows() {
        PrgState state = PrgState.of(new NopStatement());
        var loop = new WhileStatement(new ValueExp(new IntValue(1)), new NopStatement());
        assertThrows(StatementException.class, () -> loop.execute(state));
    }

    @Test
    void whileRunsZeroTimesWhenConditionInitiallyFalse() throws MyException, InterruptedException {
        IStatement prg = new CompStatement(new VarDeclStatement("v", new IntType()),
                new CompStatement(new AssignmentStatement("v", new ValueExp(new IntValue(0))),
                        new WhileStatement(
                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStatement(new PrintStatement(new VarExp("v")),
                                        new AssignmentStatement("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))))));

        PrgState state = runProgram(prg);
        assertTrue(state.getOut().toList().isEmpty());
    }

    @Test
    void whileRunsOnce() throws MyException, InterruptedException {
        IStatement prg = new CompStatement(new VarDeclStatement("v", new IntType()),
                new CompStatement(new AssignmentStatement("v", new ValueExp(new IntValue(1))),
                        new WhileStatement(
                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStatement(new PrintStatement(new VarExp("v")),
                                        new AssignmentStatement("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))))));

        PrgState state = runProgram(prg);
        assertEquals(List.of(new IntValue(1)), state.getOut().toList());
    }

    @Test
    void whileRunsMultipleTimes() throws MyException, InterruptedException {
        IStatement prg = new CompStatement(new VarDeclStatement("v", new IntType()),
                new CompStatement(new AssignmentStatement("v", new ValueExp(new IntValue(3))),
                        new WhileStatement(
                                new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                                new CompStatement(new PrintStatement(new VarExp("v")),
                                        new AssignmentStatement("v", new ArithExp(ArithOp.SUB, new VarExp("v"), new ValueExp(new IntValue(1))))))));

        PrgState state = runProgram(prg);
        assertEquals(List.of(new IntValue(3), new IntValue(2), new IntValue(1)), state.getOut().toList());
    }
}