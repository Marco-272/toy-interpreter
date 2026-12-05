package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.statement.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState runProgram(IStatement program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state,dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = runProgram(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = runProgram(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = runProgram(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");

        PrgState s = runProgram(Examples.fileExample(in.toString()));

        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithEmptyFilePrintsZeros() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");

        PrgState s = runProgram(Examples.fileExample(in.toString()));

        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState s = runProgram(Examples.EX5);
        assertEquals(new IntValue(5), s.getOut().get(0));
    }
    @Test
    void example6HeapAndSymTableAndOutMatch() throws Exception {
        PrgState s = runProgram(Examples.EX6);
        assertEquals(List.of(
                new RefValue(1, new IntType()),
                new RefValue(2, new RefType(new IntType()))
        ), s.getOut().toList());
        assertEquals(new IntValue(20), s.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), s.getHeap().get(2));
    }

    @Test
    void example7PrintsTwentyAndTwentyFive() throws Exception {
        PrgState s = runProgram(Examples.EX7);
        assertEquals(List.of(new IntValue(20), new IntValue(25)), s.getOut().toList());
    }

    @Test
    void example8PrintsTwentyAndThirtyFive() throws Exception {
        PrgState s = runProgram(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(new IntValue(30), s.getHeap().get(1));
    }

    @Test
    void example9PrintsTwentyWithSafeGarbageCollector() throws Exception {
        PrgState s = runProgram(Examples.EX9);
        assertEquals(List.of(new IntValue(20)), s.getOut().toList());
    }

    @Test
    void example10WhileLoopPrintsCountdown() throws Exception {
        PrgState s = runProgram(Examples.EX10);
        assertEquals(List.of(
                new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)
        ), s.getOut().toList());
    }

    @Test
    void twoProgramStatesHaveDistinctIds()throws MyException{
        PrgState first = PrgState.of(new NopStatement());
        PrgState second = PrgState.of(new NopStatement());

        assertNotEquals(first.getId(),second.getId());
    }

    @Test
    void isNotCompletedWorks()throws MyException{
        PrgState p = PrgState.of(new NopStatement());

        assertTrue(p.isNotCompleted());
        p.oneStep();
        assertFalse(p.isNotCompleted());
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState emptyState = PrgState.of(new NopStatement());
        try {
            emptyState.oneStep();
        } catch (Exception ignored) {}

        var repo = new Repository(emptyState,dir.resolve("log.txt").toString());
        Controller ctrl = new Controller(repo, false);
        assertThrows(StatementException.class, emptyState::oneStep);
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        runProgram(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void removeCompletedPrgFiltersOutFinishedThreads() throws MyException {
        PrgState running = PrgState.of(new NopStatement());
        PrgState finished = PrgState.of(new NopStatement());
        finished.oneStep();

        var repo = new Repository(running, dir.resolve("log.txt").toString());
        Controller ctrl = new Controller(repo, false);

        List<PrgState> remaining = ctrl.removeCompletedPrg(List.of(running, finished));
        assertEquals(List.of(running), remaining);
    }

    @Test
    void example11ConcurrentForkExecutesCorrectly() throws Exception {
        PrgState mainState = PrgState.of(Examples.EX11);
        var repo = new Repository(mainState, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(new IntValue(30), mainState.getHeap().get(1));
        assertEquals(new IntValue(10), mainState.getSymTable().lookup("v"));
        List<IValue> out = mainState.getOut().toList();
        assertEquals(4, out.size());
        assertTrue(out.containsAll(List.of(new IntValue(10), new IntValue(32), new IntValue(30))));
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildThread() throws Exception {
        IStatement prg = new CompStatement(
                new VarDeclStatement("v", new RefType(new IntType())),
                new CompStatement(
                        new NewStatement("v", new ValueExp(new IntValue(20))),
                        new CompStatement(
                                new ForkStatement(new PrintStatement(new ReadHeapExp(new VarExp("v")))),
                                new AssignmentStatement("v", new ValueExp(new RefValue(0, new IntType())))
                        )
                )
        );

        PrgState mainState = runProgram(prg);
        assertEquals(List.of(new IntValue(20)), mainState.getOut().toList());
    }
}