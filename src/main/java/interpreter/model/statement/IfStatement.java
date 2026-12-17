package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStatement(IExp cond, IStatement thenS,IStatement elseS)implements IStatement {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue condVal = cond.eval(state.getSymTable(),state.getHeap());
        if (condVal instanceof BoolValue(boolean val)) {
            if (val) {
                state.getExeStack().push(thenS);
            } else {
                state.getExeStack().push(elseS);
            }
        } else {
            throw new StatementException("If condition is not a boolean");
        }

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        thenS.typecheck(typeEnv.copy());
        elseS.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override
    public String toString() {
        return "if (" + cond + ") then (" + thenS + ") else (" + elseS + ")";
    }
}
