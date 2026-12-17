package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record VarDeclStatement(String id ,IType type) implements IStatement{

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if(symTable.isDefined(id)){
            throw new StatementException("Variable already declared");
        }
        symTable.put(id,type.defaultValue());

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(typeEnv.isDefined(id))
            throw new TypeCheckException("variable " + id + " is already defined");
        typeEnv.put(id,type);
        return typeEnv;

    }

    @Override
    public String toString() {
        return type + " " + id;
    }
}
