package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.management.BufferPoolMXBean;
import java.util.Optional;

public record ReadFileStatement(IExp exp, String varName) implements IStatement {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {

        var symTable = state.getSymTable();
        var fileTable = state.getFileTable();

        if(!symTable.isDefined(varName))
            throw new StatementException("readFile: variable " + varName + " is not declared");

        if(!symTable.lookup(varName).getType().equals((new IntType())))
            throw new StatementException("readFile: variable " + varName + " is not of type int");

        if(!((exp.eval(state.getSymTable(),state.getHeap())) instanceof StringValue fileName))
            throw new StatementException("openRFile: " + exp + " is not a string");

        if(!fileTable.isDefined(fileName)) throw new StatementException("readFile: file + " + fileName + " is not open");

        BufferedReader reader = fileTable.lookup(fileName);
        try{
            String line = reader.readLine();
            int readVal;
            if(line == null) readVal = 0;
            else readVal = Integer.parseInt(line.strip());

            symTable.put(varName,new IntValue(readVal));
        }catch(NumberFormatException e){
            throw new StatementException("readFile: line in " + fileName + " is not a valid integer");
        }catch (IOException e){
            throw new StatementException("readFile: I/O error reading " + fileName + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType())) {
            throw new TypeCheckException("readFile: file path expression is not a string");
        }
        if (!typeEnv.isDefined(varName)) {
            throw new TypeCheckException("readFile: variable " + varName + " is not declared");
        }
        if (!typeEnv.lookup(varName).equals(new IntType())) {
            throw new TypeCheckException("readFile: variable " + varName + " is not an integer");
        }
        return typeEnv;
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}
