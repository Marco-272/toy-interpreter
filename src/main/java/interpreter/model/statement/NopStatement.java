package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

public record NopStatement() implements IStatement{
    @Override
    public PrgState execute(PrgState state) throws MyException {
        return state;
    }

    @Override public String toString() { return "nop"; }
}
