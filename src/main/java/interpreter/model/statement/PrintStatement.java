package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record PrintStatement(IExp exp) implements  IStatement{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = exp.eval(state.getSymTable(),state.getHeap());
        state.getOut().add(val);
        return Optional.empty();
    }

    @Override public String toString() { return "print(" + exp + ")"; }
}
