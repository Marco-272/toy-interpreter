package interpreter.model.statement;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.type.IntType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VarDeclStatementTest {
    @Test
    void redeclaredVariableThrows() throws Exception {
        PrgState state = PrgState.of(new NopStatement());

        IStatement decl1 = new VarDeclStatement("v", new IntType());
        decl1.execute(state);

        IStatement decl2 = new VarDeclStatement("v", new IntType());
        assertThrows(StatementException.class, () -> decl2.execute(state));
    }
}