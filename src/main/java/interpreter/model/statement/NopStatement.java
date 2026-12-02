package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

public record NopStatement() implements IStatement{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        return Optional.empty();
    }

    @Override public String toString() { return "nop"; }
}
