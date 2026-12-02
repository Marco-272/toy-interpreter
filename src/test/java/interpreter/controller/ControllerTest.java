package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.statement.IStatement;
import interpreter.model.statement.NopStatement;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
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

    private PrgState runProgram(IStatement program) throws MyException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state,dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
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
    void example3PrintsTwo() throws MyException {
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
    void example5PrintsFive() throws MyException {
        PrgState s = runProgram(Examples.EX5);
        assertEquals(new IntValue(5), s.getOut().get(0));
    }
    @Test
    void example6HeapAndSymTableAndOutMatch() throws MyException {
        PrgState s = runProgram(Examples.EX6);
        assertEquals(List.of(
                new RefValue(1, new IntType()),
                new RefValue(2, new RefType(new IntType()))
        ), s.getOut().toList());
        assertEquals(new IntValue(20), s.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), s.getHeap().get(2));
    }

    @Test
    void example7PrintsTwentyAndTwentyFive() throws MyException {
        PrgState s = runProgram(Examples.EX7);
        assertEquals(List.of(new IntValue(20), new IntValue(25)), s.getOut().toList());
    }

    @Test
    void example8PrintsTwentyAndThirtyFive() throws MyException {
        PrgState s = runProgram(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(new IntValue(30), s.getHeap().get(1));
    }

    @Test
    void example9PrintsTwentyWithSafeGarbageCollector() throws MyException {
        PrgState s = runProgram(Examples.EX9);
        assertEquals(List.of(new IntValue(20)), s.getOut().toList());
    }

    @Test
    void example10WhileLoopPrintsCountdown() throws MyException {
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
}