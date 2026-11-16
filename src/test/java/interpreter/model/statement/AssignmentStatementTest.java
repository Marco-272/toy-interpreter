package interpreter.model.statement;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.statement.AssignmentStatement;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentStatementTest {
    private PrgState state;

    @BeforeEach
    void setUp(){
        state = PrgState.of(new NopStatement());

    }

    @Test
    void assignToUndeclaredVariableThrows(){
        IStatement assign = new AssignmentStatement("v",new ValueExp(new IntValue(5)));
        assertThrows(StatementException.class,()->assign.execute(state));

    }

    @Test
    void assignWithMismatchTypeThrows(){
        state.getSymTable().put("v",new IntType().defaultValue());
        IStatement assign = new AssignmentStatement("v",new ValueExp(new BoolValue(true)));

        assertThrows(StatementException.class,()->assign.execute(state));
    }
}