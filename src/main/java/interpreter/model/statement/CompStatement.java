package interpreter.model.statement;

import interpreter.model.PrgState;
import interpreter.model.adt.IStack;

import java.util.Optional;

public record CompStatement(IStatement first, IStatement second) implements IStatement {
    @Override
    public Optional<PrgState> execute(PrgState state) {
        state.getExeStack().push(second);
        state.getExeStack().push(first);
        return Optional.empty();
    }

    @Override
    public String toString() { return "(" + first + "; " + second + ")"; }
}