package interpreter.model.statement;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

public interface IStatement {
    Optional<PrgState> execute(PrgState state) throws MyException;
}