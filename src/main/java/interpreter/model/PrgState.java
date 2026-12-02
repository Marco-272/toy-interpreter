package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.statement.IStatement;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class PrgState {
    private IStack<IStatement> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private IHeap heap;
    private final int id;
    private static AtomicInteger nextId = new AtomicInteger(1);

    private static synchronized int newId() {
        return nextId.getAndIncrement();
    }
    private final IStatement originalProgram;

    public PrgState(IStack<IStatement> exeStack,
                    IDictionary<String, IValue> symTable,
                    IList<IValue> out,
                    IDictionary<StringValue,BufferedReader> fileTable,
                    IHeap heap,
                    IStatement program) {
        this.id = newId();
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = program;
        this.exeStack.push(program);
    }

    public static PrgState of(IStatement program){
        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                new MyHeap(),
                program
        );
    }
    public int getId(){return id;}
    public IStack<IStatement> getExeStack() { return exeStack; }
    public IDictionary<String, IValue> getSymTable() { return symTable; }
    public IList<IValue> getOut() { return out; }
    public IDictionary<StringValue,BufferedReader> getFileTable(){return fileTable;}
    public IHeap getHeap(){return heap;}

    public boolean isNotCompleted(){return !exeStack.isEmpty();}

    public void setExeStack(IStack<IStatement> newStack){ this.exeStack = newStack;}
    public void setSymTable(IDictionary<String,IValue> newSymTable){this.symTable = newSymTable;}
    public void setOut(IList<IValue> newOut){this.out = newOut;}
    public void setFileTable(IDictionary<StringValue,BufferedReader> newFileTable){this.fileTable = newFileTable;}
    public void setHeap(IHeap newHeap){this.heap = newHeap;}

    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty())
            throw new StatementException("program state stack is empty");
        IStatement crtStmt = exeStack.pop();
        return crtStmt.execute(this);
    }

    @Override
    public String toString() {
        return toLogString();
    }

    public String toLogString(){
        var sb = new StringBuilder();
        sb.append("Id:").append(getId()).append("\n");
        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append('\n'));
        sb.append("SymTable:\n");
        symTable.toMap().forEach((k, v) -> sb.append(k).append(" --> ").append(v).append('\n'));
        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append('\n'));
        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append('\n'));
        sb.append("Heap:\n");
        new java.util.TreeMap<>(heap.getContent()).forEach((addr, val) ->
                sb.append(addr).append(" --> ").append(val).append('\n'));
        return sb.toString();
    }
}