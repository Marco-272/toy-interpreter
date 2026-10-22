package interpreter.model.statement;

import interpreter.model.PrgState;
import interpreter.model.adt.IStack;

public record CompStatement(IStatement first, IStatement second) implements IStatement {
    @Override
    public PrgState execute(PrgState state) {
        state.getExeStack().push(second);
        state.getExeStack().push(first);
        return state;
    }

    @Override
    public String toString() { return "(" + first + "; " + second + ")"; }
}