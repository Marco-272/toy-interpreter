package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public record WhileStatement(IExp cond, IStatement body) implements IStatement{
    @Override
    public PrgState execute(PrgState state) throws MyException {
        IValue condVal = cond.eval(state.getSymTable(),state.getHeap());
        if (!(condVal instanceof BoolValue(boolean val)))
            throw new StatementException("While condition is not a boolean");

        if(val) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);

        }
        return state;
    }
    @Override public String toString() { return "(while (" + cond + ") " + body + ")"; }
}
