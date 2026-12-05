package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStatementTest {
    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStatement());
        new VarDeclStatement("v", new IntType()).execute(parent);

        var body = new AssignmentStatement("v", new ValueExp(new IntValue(32)));
        PrgState child = new ForkStatement(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());
        assertNotSame(parent.getSymTable(), child.getSymTable());

        child.oneStep();
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }
}