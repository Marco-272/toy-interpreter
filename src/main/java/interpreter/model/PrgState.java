package interpreter.model;

import interpreter.model.adt.*;
import interpreter.model.statement.IStatement;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;

public class PrgState {
    private IStack<IStatement> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private final IStatement originalProgram;

    public PrgState(IStack<IStatement> exeStack,
                    IDictionary<String, IValue> symTable,
                    IList<IValue> out,
                    IDictionary<StringValue,BufferedReader> fileTable,
                    IStatement program) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.originalProgram = program;
        this.exeStack.push(program);
    }

    public static PrgState of(IStatement program){
        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                program
        );
    }

    public IStack<IStatement> getExeStack() { return exeStack; }
    public IDictionary<String, IValue> getSymTable() { return symTable; }
    public IList<IValue> getOut() { return out; }
    public IDictionary<StringValue,BufferedReader> getFileTable(){return fileTable;}

    public void setExeStack(IStack<IStatement> newStack){ this.exeStack = newStack;}
    public void setSymTable(IDictionary<String,IValue> newSymTable){this.symTable = newSymTable;}
    public void setOut(IList<IValue> newOut){this.out = newOut;}
    public void setFileTable(IDictionary<StringValue,BufferedReader> newFileTable){this.fileTable = newFileTable;}

    @Override
    public String toString() {
        return "ExeStack:\n" + exeStack.toString() + "\n" +
                "SymTable:\n" + symTable.toString() + "\n" +
                "Out:\n" + out.toString() + "\n"+
                "FileTable:\n" + fileTable.toString() + "\n";
    }

    public String toLogString(){
        var sb = new StringBuilder();
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append('\n'));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((k, v) -> sb.append(k).append(" --> ").append(v).append('\n'));
        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append('\n'));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append('\n'));
        return sb.toString();
    }
}