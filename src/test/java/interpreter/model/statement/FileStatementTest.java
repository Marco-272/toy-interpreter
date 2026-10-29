package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStatementTest {
    @TempDir
    Path dir;

    private PrgState state;
    private ValueExp file;
    private StringValue fileNameVal;

    @BeforeEach
    void setup() throws Exception {
        Path f = dir.resolve("numbers.in");
        Files.writeString(f, "7\n");
        fileNameVal = new StringValue(f.toString());
        file = new ValueExp(fileNameVal);
        state = PrgState.of(new NopStatement());
        new VarDeclStatement("x", new IntType()).execute(state);
    }


    @Test
    void openAndCloseUpdatesFileTable() throws MyException {
        new OpenRFileStatement(file).execute(state);
        assertTrue(state.getFileTable().isDefined(fileNameVal));

        new CloseRFileStatement(file).execute(state);
        assertFalse(state.getFileTable().isDefined(fileNameVal));
    }

    @Test
    void readGivesTheNextNumberThenZeroAtTheEnd() throws MyException {
        new OpenRFileStatement(file).execute(state);
        new ReadFileStatement(file, "x").execute(state);
        assertEquals(new IntValue(7), state.getSymTable().lookup("x"));

        new ReadFileStatement(file, "x").execute(state);
        assertEquals(new IntValue(0), state.getSymTable().lookup("x"));

        new CloseRFileStatement(file).execute(state);
    }


    @Test
    void openingTheSameFileTwiceThrows() throws MyException {
        new OpenRFileStatement(file).execute(state);
        assertThrows(StatementException.class,
                () -> new OpenRFileStatement(file).execute(state));
        new CloseRFileStatement(file).execute(state);
    }

    @Test
    void openNonStringExpressionThrows() {
        var nonStringExp = new ValueExp(new IntValue(10));
        assertThrows(StatementException.class,
                () -> new OpenRFileStatement(nonStringExp).execute(state));
    }

    @Test
    void openMissingFileThrows() {
        var missingFile = new ValueExp(new StringValue(dir.resolve("missing.in").toString()));
        assertThrows(StatementException.class,
                () -> new OpenRFileStatement(missingFile).execute(state));
    }


    @Test
    void readUndeclaredVariableThrows() throws MyException {
        new OpenRFileStatement(file).execute(state);
        assertThrows(StatementException.class,
                () -> new ReadFileStatement(file, "undeclared").execute(state));
        new CloseRFileStatement(file).execute(state);
    }

    @Test
    void readIntoNonIntVariableThrows() throws MyException {
        new VarDeclStatement("b", new BoolType()).execute(state);
        new OpenRFileStatement(file).execute(state);
        assertThrows(StatementException.class,
                () -> new ReadFileStatement(file, "b").execute(state));
        new CloseRFileStatement(file).execute(state);
    }

    @Test
    void readNonStringFileExpThrows() {
        var nonStringExp = new ValueExp(new BoolValue(true));
        assertThrows(StatementException.class,
                () -> new ReadFileStatement(nonStringExp, "x").execute(state));
    }

    @Test
    void readFileNotOpenThrows() {
        assertThrows(StatementException.class,
                () -> new ReadFileStatement(file, "x").execute(state));
    }

    @Test
    void readNonIntegerLineThrows() throws Exception {
        Path badFile = dir.resolve("bad.in");
        Files.writeString(badFile, "not_a_number\n");
        var badFileExp = new ValueExp(new StringValue(badFile.toString()));

        new OpenRFileStatement(badFileExp).execute(state);
        assertThrows(StatementException.class,
                () -> new ReadFileStatement(badFileExp, "x").execute(state));
        new CloseRFileStatement(badFileExp).execute(state);
    }


    @Test
    void closeNonStringExpressionThrows() {
        var nonStringExp = new ValueExp(new IntValue(5));
        assertThrows(StatementException.class,
                () -> new CloseRFileStatement(nonStringExp).execute(state));
    }

    @Test
    void closeFileNotOpenThrows() {
        assertThrows(StatementException.class,
                () -> new CloseRFileStatement(file).execute(state));
    }
}